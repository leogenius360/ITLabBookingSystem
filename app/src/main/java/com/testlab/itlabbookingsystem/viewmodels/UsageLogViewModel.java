package com.testlab.itlabbookingsystem.viewmodels;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.testlab.itlabbookingsystem.repositories.BookingRepository;

public class UsageLogViewModel extends ViewModel {
    private BookingRepository bookingRepository;
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<String> successMessage = new MutableLiveData<>();

    public UsageLogViewModel() {
        bookingRepository = BookingRepository.getInstance();
    }

    public void logUsage(String bookingId, String resource, String action) {
        bookingRepository.logUsage(bookingId, action, resource);
        successMessage.setValue("Usage logged successfully");
    }

    public MutableLiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public MutableLiveData<String> getSuccessMessage() {
        return successMessage;
    }
}