package com.testlab.itlabbookingsystem.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.testlab.itlabbookingsystem.models.Booking;
import com.testlab.itlabbookingsystem.models.User;
import com.testlab.itlabbookingsystem.repositories.BookingRepository;
import com.testlab.itlabbookingsystem.repositories.UserRepository;

import java.util.Date;
import java.util.List;

public class BookingViewModel extends ViewModel {
    private BookingRepository bookingRepository;
    private UserRepository userRepository;
    private MutableLiveData<String> errorMessage;
    private MutableLiveData<Boolean> isLoading;
    private MutableLiveData<String> successMessage;

    public BookingViewModel() {
        bookingRepository = BookingRepository.getInstance();
        userRepository = UserRepository.getInstance();
        errorMessage = new MutableLiveData<>();
        isLoading = new MutableLiveData<>(false);
        successMessage = new MutableLiveData<>();
    }

    public LiveData<List<Booking>> getUserBookings(String userId) {
        return bookingRepository.getUserBookings(userId);
    }

    public LiveData<List<Booking>> getAllBookings() {
        return bookingRepository.getAllBookings();
    }

    public LiveData<List<Booking>> getPendingBookings() {
        return bookingRepository.getPendingBookings();
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getSuccessMessage() {
        return successMessage;
    }

    public void createBooking(String labId, String labName, Date bookingDate,
                              String startTime, String endTime, String purpose,
                              int attendeesCount) {
        User currentUser = userRepository.getCurrentUser().getValue();
        if (currentUser == null) {
            errorMessage.setValue("User not authenticated");
            return;
        }

        if (labId.isEmpty() || purpose.isEmpty() || attendeesCount <= 0) {
            errorMessage.setValue("Please fill in all required fields");
            return;
        }

        // Check for conflicts first
        isLoading.setValue(true);
        bookingRepository.checkBookingConflicts(labId, bookingDate, startTime, endTime,
                new UserRepository.OnCompleteCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean hasConflict) {
                        if (hasConflict) {
                            isLoading.setValue(false);
                            errorMessage.setValue("Time slot conflicts with existing booking");
                            return;
                        }

                        // Create booking
                        Booking booking = new Booking(labId, currentUser.getId(), bookingDate,
                                startTime, endTime, purpose, attendeesCount);
                        booking.setLabName(labName);
                        booking.setUserName(currentUser.getName());
                        booking.setUserEmail(currentUser.getEmail());

                        bookingRepository.createBooking(booking, new UserRepository.OnCompleteCallback<Booking>() {
                            @Override
                            public void onSuccess(Booking result) {
                                isLoading.setValue(false);
                                successMessage.setValue("Booking created successfully");
                            }

                            @Override
                            public void onError(Exception error) {
                                isLoading.setValue(false);
                                errorMessage.setValue("Failed to create booking: " + error.getMessage());
                            }
                        });
                    }

                    @Override
                    public void onError(Exception error) {
                        isLoading.setValue(false);
                        errorMessage.setValue("Failed to check conflicts: " + error.getMessage());
                    }
                });
    }

    public void approveBooking(String bookingId, String adminNotes) {
        updateBookingStatus(bookingId, Booking.Status.APPROVED, adminNotes, null);
    }

    public void rejectBooking(String bookingId, String rejectionReason) {
        updateBookingStatus(bookingId, Booking.Status.REJECTED, null, rejectionReason);
    }

    public void cancelBooking(String bookingId) {
        isLoading.setValue(true);
        bookingRepository.cancelBooking(bookingId, new UserRepository.OnCompleteCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                isLoading.setValue(false);
                successMessage.setValue("Booking cancelled successfully");
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to cancel booking: " + error.getMessage());
            }
        });
    }

    private void updateBookingStatus(String bookingId, Booking.Status status,
                                     String adminNotes, String rejectionReason) {
        isLoading.setValue(true);
        bookingRepository.updateBookingStatus(bookingId, status, adminNotes, rejectionReason,
                new UserRepository.OnCompleteCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        isLoading.setValue(false);
                        successMessage.setValue("Booking " + status + " successfully");
                    }

                    @Override
                    public void onError(Exception error) {
                        isLoading.setValue(false);
                        errorMessage.setValue("Failed to update booking: " + error.getMessage());
                    }
                });
    }

    public void signIn(String bookingId) {
        isLoading.setValue(true);
        bookingRepository.signIn(bookingId, new UserRepository.OnCompleteCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                isLoading.setValue(false);
                successMessage.setValue("Signed in successfully");
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to sign in: " + error.getMessage());
            }
        });
    }

    public void signOut(String bookingId) {
        isLoading.setValue(true);
        bookingRepository.signOut(bookingId, new UserRepository.OnCompleteCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                isLoading.setValue(false);
                successMessage.setValue("Signed out successfully");
            }

            @Override
            public void onError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to sign out: " + error.getMessage());
            }
        });
    }

    public void clearMessages() {
        errorMessage.setValue(null);
        successMessage.setValue(null);
    }
}
