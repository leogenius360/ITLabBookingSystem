package com.testlab.itlabbookingsystem.repositories;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import com.testlab.itlabbookingsystem.models.User;

import java.util.List;

public class UserRepository {
    private static UserRepository instance;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private MutableLiveData<User> currentUserLiveData;

    private UserRepository() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUserLiveData = new MutableLiveData<>();

        // Listen to auth state changes
        auth.addAuthStateListener(firebaseAuth -> {
            FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
            if (firebaseUser != null) {
                loadCurrentUser(firebaseUser.getUid());
            } else {
                currentUserLiveData.setValue(null);
            }
        });
    }

    public static UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    public LiveData<User> getCurrentUser() {
        return currentUserLiveData;
    }

    public void loadCurrentUser(String userId) {
        db.collection("users").document(userId)
                .addSnapshotListener((documentSnapshot, e) -> {
                    if (e != null) {
                        currentUserLiveData.setValue(null);
                        return;
                    }

                    if (documentSnapshot != null && documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        if (user != null) {
                            user.setId(documentSnapshot.getId());
                            currentUserLiveData.setValue(user);
                        }
                    }
                });
    }

    public void createUser(User user, OnCompleteCallback<User> callback) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser != null) {
            user.setId(firebaseUser.getUid());
            user.setEmail(firebaseUser.getEmail());

            db.collection("users").document(firebaseUser.getUid())
                    .set(user)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(user))
                    .addOnFailureListener(callback::onError);
        } else {
            callback.onError(new Exception("No authenticated user"));
        }
    }

    public void updateUser(User user, OnCompleteCallback<User> callback) {
        if (user.getId() != null) {
            db.collection("users").document(user.getId())
                    .set(user)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(user))
                    .addOnFailureListener(callback::onError);
        }
    }

    public void getAllUsers(OnCompleteCallback<List<User>> callback) {
        db.collection("users")
                .orderBy("name")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<User> users = queryDocumentSnapshots.toObjects(User.class);
                    for (int i = 0; i < users.size(); i++) {
                        users.get(i).setId(queryDocumentSnapshots.getDocuments().get(i).getId());
                    }
                    callback.onSuccess(users);
                })
                .addOnFailureListener(callback::onError);
    }

    public void signIn(String email, String password, OnCompleteCallback<FirebaseUser> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> callback.onSuccess(authResult.getUser()))
                .addOnFailureListener(callback::onError);
    }

    public void signUp(String email, String password, OnCompleteCallback<FirebaseUser> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> callback.onSuccess(authResult.getUser()))
                .addOnFailureListener(callback::onError);
    }

    public void signOut() {
        auth.signOut();
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    // Callback interface
    public interface OnCompleteCallback<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }
}