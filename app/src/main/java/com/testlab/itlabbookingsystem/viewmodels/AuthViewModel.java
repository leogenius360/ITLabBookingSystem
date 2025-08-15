package com.testlab.itlabbookingsystem.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;

import com.testlab.itlabbookingsystem.models.User;
import com.testlab.itlabbookingsystem.repositories.UserRepository;

public class AuthViewModel extends ViewModel {
    private UserRepository userRepository;
    private MutableLiveData<String> errorMessage;
    private MutableLiveData<Boolean> isLoading;

    public AuthViewModel() {
        userRepository = UserRepository.getInstance();
        errorMessage = new MutableLiveData<>();
        isLoading = new MutableLiveData<>(false);
    }

    public LiveData<User> getCurrentUser() {
        return userRepository.getCurrentUser();
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void signIn(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            errorMessage.setValue("Please fill in all fields");
            return;
        }

        isLoading.setValue(true);
        userRepository.signIn(email, password, new UserRepository.OnCompleteCallback<FirebaseUser>() {
            @Override
            public void onSuccess(FirebaseUser result) {
                isLoading.setValue(false);
                // User will be loaded automatically by the repository
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue(error.getMessage());
            }
        });
    }

    public void signUp(String email, String password, String name, String role,
                       String studentId, String staffId) {
        if (email.isEmpty() || password.isEmpty() || name.isEmpty() || role.isEmpty()) {
            errorMessage.setValue("Please fill in all required fields");
            return;
        }

        isLoading.setValue(true);
        userRepository.signUp(email, password, new UserRepository.OnCompleteCallback<FirebaseUser>() {
            @Override
            public void onSuccess(FirebaseUser firebaseUser) {
                // Create user profile
                User user = new User(name, email, role);
                user.setStudentId(studentId);
                user.setStaffId(staffId);

                userRepository.createUser(user, new UserRepository.OnCompleteCallback<User>() {
                    @Override
                    public void onSuccess(User result) {
                        isLoading.setValue(false);
                    }

                    @Override
                    public void onError(Exception error) {
                        isLoading.setValue(false);
                        errorMessage.setValue("Failed to create user profile: " + error.getMessage());
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue(error.getMessage());
            }
        });
    }

    public void signOut() {
        userRepository.signOut();
    }

    public boolean isLoggedIn() {
        return userRepository.isLoggedIn();
    }

    public void clearErrorMessage() {
        errorMessage.setValue(null);
    }
}
