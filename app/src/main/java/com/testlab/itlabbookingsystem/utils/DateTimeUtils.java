package com.testlab.itlabbookingsystem.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DateTimeUtils {

    private static final String DATE_FORMAT = "dd/MM/yyyy";
    private static final String TIME_FORMAT = "HH:mm";
    private static final String DATETIME_FORMAT = "dd/MM/yyyy HH:mm";
    private static final String ISO_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

    public static String formatDate(Date date) {
        if (date == null) return "N/A";
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        return formatter.format(date);
    }

    public static String formatTime(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat(TIME_FORMAT, Locale.getDefault());
        return formatter.format(date);
    }

    public static String formatDateTime(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat(DATETIME_FORMAT, Locale.getDefault());
        return formatter.format(date);
    }

    public static String formatDateForDisplay(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());
        return formatter.format(date);
    }

    public static Date parseDate(String dateString) {
        try {
            SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            return formatter.parse(dateString);
        } catch (Exception e) {
            return null;
        }
    }

    public static Date parseTime(String timeString) {
        try {
            SimpleDateFormat formatter = new SimpleDateFormat(TIME_FORMAT, Locale.getDefault());
            return formatter.parse(timeString);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isTimeAfter(String time1, String time2) {
        Date date1 = parseTime(time1);
        Date date2 = parseTime(time2);
        return date1 != null && date2 != null && date1.after(date2);
    }

    public static boolean isDateToday(Date date) {
        Calendar today = Calendar.getInstance();
        Calendar compareDate = Calendar.getInstance();
        compareDate.setTime(date);

        return today.get(Calendar.YEAR) == compareDate.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == compareDate.get(Calendar.DAY_OF_YEAR);
    }

    public static boolean isDateInFuture(Date date) {
        return date.after(new Date());
    }

    public static boolean isDateInPast(Date date) {
        return date.before(new Date());
    }

    public static Date getDateAtStartOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    public static Date getDateAtEndOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    public static String getDayOfWeek(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("EEEE", Locale.getDefault());
        return formatter.format(date);
    }

    public static Date addDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }

    public static Date addHours(Date date, int hours) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.HOUR_OF_DAY, hours);
        return calendar.getTime();
    }

    public static long getDifferenceInMinutes(Date startDate, Date endDate) {
        long diffInMillies = endDate.getTime() - startDate.getTime();
        return diffInMillies / (60 * 1000);
    }

    public static long getDifferenceInHours(Date startDate, Date endDate) {
        return getDifferenceInMinutes(startDate, endDate) / 60;
    }

    public static Date getCurrentUTCTime() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        return calendar.getTime();
    }

    public static String formatToISO(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat(ISO_FORMAT, Locale.getDefault());
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        return formatter.format(date);
    }
}