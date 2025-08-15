package com.testlab.itlabbookingsystem.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.testlab.itlabbookingsystem.models.Attendance;
import com.testlab.itlabbookingsystem.models.Booking;
import com.testlab.itlabbookingsystem.models.UsageLog;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BookingRepository {
    private static BookingRepository instance;
    private FirebaseFirestore db;

    private BookingRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public static BookingRepository getInstance() {
        if (instance == null) {
            instance = new BookingRepository();
        }
        return instance;
    }

    public LiveData<List<Booking>> getUserBookings(String userId) {
        MutableLiveData<List<Booking>> bookingsLiveData = new MutableLiveData<>();

        db.collection("bookings")
                .whereEqualTo("userId", userId)
                .orderBy("bookingDate", Query.Direction.DESCENDING)
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        return;
                    }

                    if (queryDocumentSnapshots != null) {
                        List<Booking> bookings = queryDocumentSnapshots.toObjects(Booking.class);
                        for (int i = 0; i < bookings.size(); i++) {
                            bookings.get(i).setId(queryDocumentSnapshots.getDocuments().get(i).getId());
                        }
                        bookingsLiveData.setValue(bookings);
                    }
                });

        return bookingsLiveData;
    }

    public LiveData<List<Booking>> getAllBookings() {
        MutableLiveData<List<Booking>> bookingsLiveData = new MutableLiveData<>();

        db.collection("bookings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        return;
                    }

                    if (queryDocumentSnapshots != null) {
                        List<Booking> bookings = queryDocumentSnapshots.toObjects(Booking.class);
                        for (int i = 0; i < bookings.size(); i++) {
                            bookings.get(i).setId(queryDocumentSnapshots.getDocuments().get(i).getId());
                        }
                        bookingsLiveData.setValue(bookings);
                    }
                });

        return bookingsLiveData;
    }

    public LiveData<List<UsageLog>> getUsageLogs(String bookingId) {
        MutableLiveData<List<UsageLog>> logsLiveData = new MutableLiveData<>();

        db.collection("usage_logs")
                .whereEqualTo("bookingId", bookingId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;

                    List<UsageLog> logs = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : value) {
                        UsageLog log = doc.toObject(UsageLog.class);
                        log.setId(doc.getId());
                        logs.add(log);
                    }
                    logsLiveData.setValue(logs);
                });

        return logsLiveData;
    }
    public LiveData<List<Booking>> getPendingBookings() {
        MutableLiveData<List<Booking>> bookingsLiveData = new MutableLiveData<>();

        db.collection("bookings")
                .whereEqualTo("status", Booking.Status.PENDING.name())
                .orderBy("createdAt")
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        return;
                    }

                    if (queryDocumentSnapshots != null) {
                        List<Booking> bookings = queryDocumentSnapshots.toObjects(Booking.class);
                        for (int i = 0; i < bookings.size(); i++) {
                            bookings.get(i).setId(queryDocumentSnapshots.getDocuments().get(i).getId());
                        }
                        bookingsLiveData.setValue(bookings);
                    }
                });

        return bookingsLiveData;
    }

    public void createBooking(Booking booking, UserRepository.OnCompleteCallback<Booking> callback) {
        db.collection("bookings")
                .add(booking)
                .addOnSuccessListener(documentReference -> {
                    booking.setId(documentReference.getId());
                    callback.onSuccess(booking);
                })
                .addOnFailureListener(callback::onError);
    }

    public void updateBookingStatus(String bookingId, Booking.Status status,
                                    String adminNotes, String rejectionReason,
                                    UserRepository.OnCompleteCallback<Void> callback) {
        db.collection("bookings").document(bookingId)
                .update(
                        "status", status.name(),
                        "adminNotes", adminNotes,
                        "rejectionReason", rejectionReason,
                        "updatedAt", new Date()
                )
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    public void cancelBooking(String bookingId, UserRepository.OnCompleteCallback<Void> callback) {
        db.collection("bookings").document(bookingId)
                .update(
                        "status", Booking.Status.CANCELLED.getValue(),
                        "updatedAt", new Date()
                )
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    public void checkBookingConflicts(String labId, Date bookingDate, String startTime,
                                      String endTime, UserRepository.OnCompleteCallback<Boolean> callback) {
        db.collection("bookings")
                .whereEqualTo("labId", labId)
                .whereEqualTo("bookingDate", bookingDate)
                .whereIn("status", List.of(Booking.Status.APPROVED.getValue(), Booking.Status.PENDING.getValue()))
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    boolean hasConflict = false;

                    for (int i = 0; i < queryDocumentSnapshots.size(); i++) {
                        Booking existingBooking = queryDocumentSnapshots.getDocuments().get(i).toObject(Booking.class);

                        // Check time overlap
                        assert existingBooking != null;
                        if (isTimeOverlapping(startTime, endTime,
                                existingBooking.getStartTime(), existingBooking.getEndTime())) {
                            hasConflict = true;
                            break;
                        }
                    }

                    callback.onSuccess(hasConflict);
                })
                .addOnFailureListener(callback::onError);
    }

    private boolean isTimeOverlapping(String start1, String end1, String start2, String end2) {
        // Convert time strings to minutes for comparison
        int start1Minutes = timeToMinutes(start1);
        int end1Minutes = timeToMinutes(end1);
        int start2Minutes = timeToMinutes(start2);
        int end2Minutes = timeToMinutes(end2);

        return start1Minutes < end2Minutes && end1Minutes > start2Minutes;
    }

    private int timeToMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    // Attendance methods
    public void signIn(String bookingId, UserRepository.OnCompleteCallback<Void> callback) {
        Attendance attendance = new Attendance(new Date());

        db.collection("bookings").document(bookingId)
                .update("attendance", attendance)
                .addOnSuccessListener(aVoid -> {
                    // Log the sign-in
                    logUsage(bookingId, "SIGN_IN", null);
                    callback.onSuccess(null);
                })
                .addOnFailureListener(callback::onError);
    }

    public void signOut(String bookingId, UserRepository.OnCompleteCallback<Void> callback) {
        db.collection("bookings").document(bookingId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Booking booking = documentSnapshot.toObject(Booking.class);
                        if (booking != null && booking.getAttendance() != null) {
                            booking.getAttendance().setSignOutTime(new Date());

                            db.collection("bookings").document(bookingId)
                                    .update("attendance", booking.getAttendance())
                                    .addOnSuccessListener(aVoid -> {
                                        // Log the sign-out
                                        logUsage(bookingId, "SIGN_OUT", null);
                                        callback.onSuccess(null);
                                    })
                                    .addOnFailureListener(callback::onError);
                        }
                    }
                })
                .addOnFailureListener(callback::onError);
    }

    public void logUsage(String bookingId, String action, String resource) {
        // Get booking details for logging
        db.collection("bookings").document(bookingId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Booking booking = documentSnapshot.toObject(Booking.class);
                        if (booking != null) {
                            UsageLog log = new UsageLog(bookingId, booking.getLabId(), booking.getUserId(), action);
                            log.setResourceUsed(resource);

                            db.collection("usage_logs")
                                    .add(log);
                        }
                    }
                });
    }
}
