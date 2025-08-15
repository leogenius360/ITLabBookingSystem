package com.testlab.itlabbookingsystem.utils;

public class Constants {
    // Firebase Collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_LABS = "labs";
    public static final String COLLECTION_BOOKINGS = "bookings";
    public static final String COLLECTION_USAGE_LOGS = "usage_logs";
    public static final String COLLECTION_FCM_TOKENS = "fcm_tokens";

    // User Roles
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_STUDENT = "student";
    public static final String ROLE_FACULTY = "faculty";
    public static final String ROLE_STAFF = "staff";

    // Booking Status
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_APPROVED = "approved";
    public static final String STATUS_REJECTED = "rejected";
    public static final String STATUS_CANCELLED = "cancelled";
    public static final String STATUS_COMPLETED = "completed";

    // Days of Week
    public static final String[] DAYS_OF_WEEK = {
            "Sunday", "Monday", "Tuesday", "Wednesday",
            "Thursday", "Friday", "Saturday"
    };

    // Time Slots
    public static final String[] TIME_SLOTS = {
            "08:00", "09:00", "10:00", "11:00", "12:00", "13:00",
            "14:00", "15:00", "16:00", "17:00", "18:00", "19:00"
    };

    // Preferences
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_USER_ROLE = "user_role";
    public static final String PREF_FCM_TOKEN = "fcm_token";

    // Intent Extras
    public static final String EXTRA_LAB_ID = "lab_id";
    public static final String EXTRA_BOOKING_ID = "booking_id";
    public static final String EXTRA_USER_ID = "user_id";

    // Notification Types
    public static final String NOTIFICATION_BOOKING_APPROVED = "booking_approved";
    public static final String NOTIFICATION_BOOKING_REJECTED = "booking_rejected";
    public static final String NOTIFICATION_BOOKING_REMINDER = "booking_reminder";

    // Validation Rules
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_BOOKING_DURATION_HOURS = 8;
    public static final int MIN_ATTENDEES = 1;
    public static final int BOOKING_ADVANCE_DAYS = 30;
}