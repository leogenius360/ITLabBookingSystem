package com.testlab.itlabbookingsystem.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.testlab.itlabbookingsystem.models.Lab;
import com.testlab.itlabbookingsystem.repositories.LabRepository;
import com.testlab.itlabbookingsystem.repositories.UserRepository;

import java.util.List;

public class LabViewModel extends ViewModel {
    private LabRepository labRepository;
    private MutableLiveData<String> errorMessage;
    private MutableLiveData<Boolean> isLoading;
    private MutableLiveData<Lab> selectedLab;
    private MutableLiveData<Boolean> operationSuccess;

    public LabViewModel() {
        labRepository = LabRepository.getInstance();
        errorMessage = new MutableLiveData<>();
        isLoading = new MutableLiveData<>(false);
        selectedLab = new MutableLiveData<>();
        operationSuccess = new MutableLiveData<>();
    }

    // Get all active labs
    public LiveData<List<Lab>> getLabs() {
        return labRepository.getLabs();
    }

    // Get all labs (active + inactive) for management
    public LiveData<List<Lab>> getAllLabs() {
        return labRepository.getAllLabs();
    }

    public void loadLabs() {
        isLoading.setValue(true);
        labRepository.refreshLabs();
    }

    public void refreshLabs() {
        isLoading.setValue(true);
        labRepository.refreshLabs();
    }

    // Load all labs (active + inactive)
    public void loadAllLabs() {
        isLoading.setValue(true);
        labRepository.loadAllLabs(new UserRepository.OnCompleteCallback<List<Lab>>() {
            @Override
            public void onSuccess(List<Lab> result) {
                isLoading.setValue(false);
                operationSuccess.setValue(true);
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue(error.getMessage());
                operationSuccess.setValue(false);
            }
        });
    }

    public void loadLabById(String labId) {
        if (labId == null || labId.isEmpty()) {
            errorMessage.setValue("Invalid lab ID");
            return;
        }

        isLoading.setValue(true);
        labRepository.getLabById(labId, new UserRepository.OnCompleteCallback<Lab>() {
            @Override
            public void onSuccess(Lab result) {
                isLoading.setValue(false);
                selectedLab.setValue(result);
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue(error.getMessage());
                selectedLab.setValue(null);
            }
        });
    }

    public void createLab(Lab lab) {
        if (lab == null) {
            errorMessage.setValue("Lab data is required");
            return;
        }

        if (!validateLab(lab)) {
            return; // Error message set by validateLab
        }

        isLoading.setValue(true);
        labRepository.createLab(lab, new UserRepository.OnCompleteCallback<Lab>() {
            @Override
            public void onSuccess(Lab result) {
                isLoading.setValue(false);
                selectedLab.setValue(result);
                operationSuccess.setValue(true);
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue(error.getMessage());
                operationSuccess.setValue(false);
            }
        });
    }

    public void updateLab(Lab lab) {
        if (lab == null) {
            errorMessage.setValue("Lab data is required");
            return;
        }

        if (lab.getId() == null || lab.getId().isEmpty()) {
            errorMessage.setValue("Lab ID is required for update");
            return;
        }

        if (!validateLab(lab)) {
            return; // Error message set by validateLab
        }

        isLoading.setValue(true);
        labRepository.updateLab(lab, new UserRepository.OnCompleteCallback<Lab>() {
            @Override
            public void onSuccess(Lab result) {
                isLoading.setValue(false);
                selectedLab.setValue(result);
                operationSuccess.setValue(true);
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue(error.getMessage());
                operationSuccess.setValue(false);
            }
        });
    }

    public void deleteLab(String labId) {
        if (labId == null || labId.isEmpty()) {
            errorMessage.setValue("Lab ID is required");
            return;
        }

        isLoading.setValue(true);
        labRepository.deleteLab(labId, new UserRepository.OnCompleteCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                isLoading.setValue(false);
                operationSuccess.setValue(true);
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue(error.getMessage());
                operationSuccess.setValue(false);
            }
        });
    }

    public void hardDeleteLab(String labId) {
        if (labId == null || labId.isEmpty()) {
            errorMessage.setValue("Lab ID is required");
            return;
        }

        isLoading.setValue(true);
        labRepository.hardDeleteLab(labId, new UserRepository.OnCompleteCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                isLoading.setValue(false);
                operationSuccess.setValue(true);
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue(error.getMessage());
                operationSuccess.setValue(false);
            }
        });
    }

    public void searchLabs(String query) {
        isLoading.setValue(true);
        labRepository.searchLabs(query, new UserRepository.OnCompleteCallback<List<Lab>>() {
            @Override
            public void onSuccess(List<Lab> result) {
                isLoading.setValue(false);
                // You might want to have a separate LiveData for search results
                operationSuccess.setValue(true);
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue(error.getMessage());
                operationSuccess.setValue(false);
            }
        });
    }

    public void getLabsByCapacity(int minCapacity) {
        isLoading.setValue(true);
        labRepository.getLabsByCapacity(minCapacity, new UserRepository.OnCompleteCallback<List<Lab>>() {
            @Override
            public void onSuccess(List<Lab> result) {
                isLoading.setValue(false);
                operationSuccess.setValue(true);
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue(error.getMessage());
                operationSuccess.setValue(false);
            }
        });
    }

    public void updateLabAvailableSlots(String labId, int newAvailableSlots) {
        if (labId == null || labId.isEmpty()) {
            errorMessage.setValue("Lab ID is required");
            return;
        }

        if (newAvailableSlots < 0) {
            errorMessage.setValue("Available slots cannot be negative");
            return;
        }

        isLoading.setValue(true);
        labRepository.updateLabAvailableSlots(labId, newAvailableSlots,
                new UserRepository.OnCompleteCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        isLoading.setValue(false);
                        operationSuccess.setValue(true);
                    }

                    @Override
                    public void onError(Exception error) {
                        isLoading.setValue(false);
                        errorMessage.setValue(error.getMessage());
                        operationSuccess.setValue(false);
                    }
                });
    }

    private boolean validateLab(Lab lab) {
        if (lab.getName() == null || lab.getName().trim().isEmpty()) {
            errorMessage.setValue("Lab name is required");
            return false;
        }

        if (lab.getName().trim().length() > 50) {
            errorMessage.setValue("Lab name is too long (max 50 characters)");
            return false;
        }

        if (lab.getCapacity() <= 0) {
            errorMessage.setValue("Lab capacity must be greater than 0");
            return false;
        }

        if (lab.getCapacity() > 1000) {
            errorMessage.setValue("Lab capacity is too large (max 1000)");
            return false;
        }

        if (lab.getDescription() != null && lab.getDescription().length() > 500) {
            errorMessage.setValue("Description is too long (max 500 characters)");
            return false;
        }

        // Validate image URL if provided
        if (lab.getImageUrl() != null && !lab.getImageUrl().isEmpty()) {
            if (!isValidUrl(lab.getImageUrl())) {
                errorMessage.setValue("Invalid image URL format");
                return false;
            }
        }

        return true;
    }

    private boolean isValidUrl(String url) {
        try {
            java.net.URL urlObj = new java.net.URL(url);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Getters for LiveData
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Lab> getSelectedLab() {
        return selectedLab;
    }

    public LiveData<Boolean> getOperationSuccess() {
        return operationSuccess;
    }

    // Utility methods
    public void selectLab(Lab lab) {
        selectedLab.setValue(lab);
    }

    public void clearErrorMessage() {
        errorMessage.setValue(null);
    }

    public void clearSelectedLab() {
        selectedLab.setValue(null);
    }

    public void resetOperationSuccess() {
        operationSuccess.setValue(null);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        // Clean up repository listeners
        if (labRepository != null) {
            labRepository.cleanup();
        }
    }
}