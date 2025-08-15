package com.testlab.itlabbookingsystem.repositories;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import com.testlab.itlabbookingsystem.models.Lab;

import java.util.ArrayList;
import java.util.List;

public class LabRepository {
    private static LabRepository instance;
    private FirebaseFirestore db;
    private MutableLiveData<List<Lab>> labsLiveData;
    private MutableLiveData<List<Lab>> allLabsLiveData;
    private ListenerRegistration labsListener;
    private ListenerRegistration allLabsListener;

    private LabRepository() {
        db = FirebaseFirestore.getInstance();
        labsLiveData = new MutableLiveData<>();
        allLabsLiveData = new MutableLiveData<>();
        loadLabs();
    }

    public static LabRepository getInstance() {
        if (instance == null) {
            instance = new LabRepository();
        }
        return instance;
    }

    public LiveData<List<Lab>> getLabs() {
        return labsLiveData;
    }

    public LiveData<List<Lab>> getAllLabs() {
        return allLabsLiveData;
    }

    private void loadLabs() {
        if (labsListener != null) {
            labsListener.remove();
        }

        labsListener = db.collection("labs")
                .whereEqualTo("active", true)
                .orderBy("name")
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        Log.e("LabRepository", "Error loading labs", e);
                        labsLiveData.postValue(new ArrayList<>());
                        return;
                    }

                    if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                        List<Lab> labs = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            Lab lab = doc.toObject(Lab.class);
                            lab.setId(doc.getId());
                            labs.add(lab);
                        }
                        labsLiveData.postValue(labs);
                    } else {
                        labsLiveData.postValue(new ArrayList<>());
                    }
                });
    }

    public void loadAllLabs(UserRepository.OnCompleteCallback<List<Lab>> callback) {
        // Real-time updates for all labs
        if (allLabsListener != null) {
            allLabsListener.remove();
        }

        allLabsListener = db.collection("labs")
                .orderBy("name")
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        allLabsLiveData.setValue(new ArrayList<>());
                        if (callback != null) callback.onError(e);
                        return;
                    }

                    if (queryDocumentSnapshots != null) {
                        List<Lab> labs = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            Lab lab = doc.toObject(Lab.class);
                            lab.setId(doc.getId());
                            labs.add(lab);
                        }
                        allLabsLiveData.setValue(labs);
                        if (callback != null) callback.onSuccess(labs);
                    }
                });
    }

    public void refreshLabs() {
        loadLabs();
    }

    public void getLabById(String labId, UserRepository.OnCompleteCallback<Lab> callback) {
        if (labId == null || labId.isEmpty()) {
            callback.onError(new IllegalArgumentException("Lab ID cannot be null or empty"));
            return;
        }

        db.collection("labs").document(labId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Lab lab = documentSnapshot.toObject(Lab.class);
                        if (lab != null) {
                            lab.setId(documentSnapshot.getId());
                            callback.onSuccess(lab);
                        } else {
                            callback.onError(new Exception("Failed to parse lab data"));
                        }
                    } else {
                        callback.onError(new Exception("Lab not found"));
                    }
                })
                .addOnFailureListener(callback::onError);
    }

    public void createLab(Lab lab, UserRepository.OnCompleteCallback<Lab> callback) {
        if (lab == null) {
            callback.onError(new IllegalArgumentException("Lab cannot be null"));
            return;
        }

        // Set creation timestamp
        lab.setCreatedAt(System.currentTimeMillis());
        lab.setUpdatedAt(System.currentTimeMillis());

        db.collection("labs")
                .add(lab)
                .addOnSuccessListener(documentReference -> {
                    lab.setId(documentReference.getId());
                    callback.onSuccess(lab);
                })
                .addOnFailureListener(e -> {
                    callback.onError(new Exception("Failed to create lab: " + e.getMessage()));
                });
    }

    public void updateLab(Lab lab, UserRepository.OnCompleteCallback<Lab> callback) {
        if (lab == null || lab.getId() == null) {
            callback.onError(new IllegalArgumentException("Lab and Lab ID cannot be null"));
            return;
        }

        // Update timestamp
        lab.setUpdatedAt(System.currentTimeMillis());

        db.collection("labs").document(lab.getId())
                .set(lab)
                .addOnSuccessListener(aVoid -> callback.onSuccess(lab))
                .addOnFailureListener(e -> {
                    callback.onError(new Exception("Failed to update lab: " + e.getMessage()));
                });
    }

    public void deleteLab(String labId, UserRepository.OnCompleteCallback<Void> callback) {
        if (labId == null || labId.isEmpty()) {
            callback.onError(new IllegalArgumentException("Lab ID cannot be null or empty"));
            return;
        }

        // Soft delete - mark as inactive and update timestamp
        db.collection("labs").document(labId)
                .update("active", false, "updatedAt", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> {
                    callback.onError(new Exception("Failed to delete lab: " + e.getMessage()));
                });
    }

    public void hardDeleteLab(String labId, UserRepository.OnCompleteCallback<Void> callback) {
        if (labId == null || labId.isEmpty()) {
            callback.onError(new IllegalArgumentException("Lab ID cannot be null or empty"));
            return;
        }

        db.collection("labs").document(labId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> {
                    callback.onError(new Exception("Failed to permanently delete lab: " + e.getMessage()));
                });
    }

    public void searchLabs(String query, UserRepository.OnCompleteCallback<List<Lab>> callback) {
        if (query == null || query.trim().isEmpty()) {
            callback.onSuccess(new ArrayList<>());
            return;
        }

        String searchTerm = query.toLowerCase().trim();

        db.collection("labs")
                .whereEqualTo("active", true)
                .orderBy("name")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Lab> filteredLabs = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Lab lab = doc.toObject(Lab.class);
                        lab.setId(doc.getId());

                        // Simple text search in name and description
                        if (lab.getName().toLowerCase().contains(searchTerm) ||
                                (lab.getDescription() != null &&
                                        lab.getDescription().toLowerCase().contains(searchTerm))) {
                            filteredLabs.add(lab);
                        }
                    }
                    callback.onSuccess(filteredLabs);
                })
                .addOnFailureListener(e -> {
                    callback.onError(new Exception("Search failed: " + e.getMessage()));
                });
    }

    public void getLabsByCapacity(int minCapacity, UserRepository.OnCompleteCallback<List<Lab>> callback) {
        db.collection("labs")
                .whereEqualTo("active", true)
                .whereGreaterThanOrEqualTo("capacity", minCapacity)
                .orderBy("capacity")
                .orderBy("name")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Lab> labs = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Lab lab = doc.toObject(Lab.class);
                        lab.setId(doc.getId());
                        labs.add(lab);
                    }
                    callback.onSuccess(labs);
                })
                .addOnFailureListener(e -> {
                    callback.onError(new Exception("Failed to get labs by capacity: " + e.getMessage()));
                });
    }

    public void updateLabAvailableSlots(String labId, int newAvailableSlots,
                                        UserRepository.OnCompleteCallback<Void> callback) {
        if (labId == null || labId.isEmpty()) {
            callback.onError(new IllegalArgumentException("Lab ID cannot be null or empty"));
            return;
        }

        if (newAvailableSlots < 0) {
            callback.onError(new IllegalArgumentException("Available slots cannot be negative"));
            return;
        }

        db.collection("labs").document(labId)
                .update("availableSlots", newAvailableSlots, "updatedAt", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> {
                    callback.onError(new Exception("Failed to update available slots: " + e.getMessage()));
                });
    }

    // Clean up listeners when repository is destroyed
    public void cleanup() {
        if (labsListener != null) {
            labsListener.remove();
            labsListener = null;
        }
        if (allLabsListener != null) {
            allLabsListener.remove();
            allLabsListener = null;
        }
    }
}