package com.testlab.itlabbookingsystem;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.util.Log;

import com.google.firebase.FirebaseApp;

public class LabBookingApp extends Application {
    public static final String BOOKING_CHANNEL_ID = "booking_channel";
    private static final String TAG = "LabBookingApp";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "LabBookingApp onCreate: Starting FirebaseApp initialization..."); // <--- Log 1
        try {
            FirebaseApp.initializeApp(this);
            Log.d(TAG, "LabBookingApp onCreate: FirebaseApp initialized successfully!"); // <--- Log 2
        } catch (IllegalStateException e) {
            Log.e(TAG, "LabBookingApp onCreate: ERROR during FirebaseApp initialization: " + e.getMessage()); // <--- Log 3
        }
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    BOOKING_CHANNEL_ID,
                    "Booking Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications for booking updates");

            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }
}