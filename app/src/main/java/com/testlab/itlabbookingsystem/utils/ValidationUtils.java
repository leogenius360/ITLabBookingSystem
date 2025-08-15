package com.testlab.itlabbookingsystem.utils;

import android.util.Patterns;
import java.util.Date;
import java.util.regex.Pattern;

public class ValidationUtils {

    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s]+$");
    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("^[0-9]{6,10}$");
    private static final Pattern STAFF_ID_PATTERN = Pattern.compile("^[A-Z]{2}[0-9]{4,6}$");

    public static boolean isValidEmail(String email) {
        return email != null && !email.trim().isEmpty() &&
                Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= Constants.MIN_PASSWORD_LENGTH;
    }

    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty() &&
                name.trim().length() >= 2 && NAME_PATTERN.matcher(name.trim()).matches();
    }

    public static boolean isValidStudentId(String studentId) {
        return studentId != null && STUDENT_ID_PATTERN.matcher(studentId).matches();
    }

    public static boolean isValidStaffId(String staffId) {
        return staffId != null && STAFF_ID_PATTERN.matcher(staffId).matches();
    }

    public static boolean isValidRole(String role) {
        return role != null && (role.equals(Constants.ROLE_ADMIN) ||
                role.equals(Constants.ROLE_STUDENT) ||
                role.equals(Constants.ROLE_FACULTY) ||
                role.equals(Constants.ROLE_STAFF));
    }

    public static boolean isValidTimeSlot(String time) {
        if (time == null || time.trim().isEmpty()) return false;

        try {
            String[] parts = time.split(":");
            if (parts.length != 2) return false;

            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);

            return hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidBookingDuration(String startTime, String endTime) {
        if (!isValidTimeSlot(startTime) || !isValidTimeSlot(endTime)) {
            return false;
        }

        Date start = DateTimeUtils.parseTime(startTime);
        Date end = DateTimeUtils.parseTime(endTime);

        if (start == null || end == null) return false;

        long durationHours = DateTimeUtils.getDifferenceInHours(start, end);
        return durationHours > 0 && durationHours <= Constants.MAX_BOOKING_DURATION_HOURS;
    }

    public static boolean isValidBookingDate(Date bookingDate) {
        if (bookingDate == null) return false;

        Date today = DateTimeUtils.getDateAtStartOfDay(new Date());
        Date maxDate = DateTimeUtils.addDays(today, Constants.BOOKING_ADVANCE_DAYS);

        return !bookingDate.before(today) && !bookingDate.after(maxDate);
    }

    public static boolean isValidAttendeeCount(int attendees, int maxCapacity) {
        return attendees >= Constants.MIN_ATTENDEES && attendees <= maxCapacity;
    }

    public static String getPasswordRequirements() {
        return "Password must be at least " + Constants.MIN_PASSWORD_LENGTH + " characters long";
    }

    public static String getNameRequirements() {
        return "Name must contain only letters and spaces, minimum 2 characters";
    }

    public static String getStudentIdRequirements() {
        return "Student ID must be 6-10 digits";
    }

    public static String getStaffIdRequirements() {
        return "Staff ID must be 2 letters followed by 4-6 digits (e.g., AB1234)";
    }
}
