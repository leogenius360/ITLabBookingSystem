package com.testlab.itlabbookingsystem.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.firebase.firestore.PropertyName;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class Booking implements Parcelable, Serializable {

    public enum Status {
        @PropertyName("pending") PENDING("pending"),
        @PropertyName("approved") APPROVED("approved"),
        @PropertyName("rejected") REJECTED("rejected"),
        @PropertyName("cancelled") CANCELLED("cancelled"),
        @PropertyName("completed") COMPLETED("completed");

        private final String value;
        Status(String value) { this.value = value; }
        public String getValue() { return value; }

    }

    private String id;
    private String labId;
    private String labName;
    private String userId;
    private String userName;
    private String userEmail;
    private Date bookingDate;
    private String startTime;
    private String endTime;
    private String purpose;
    private int attendeesCount;
    private Status status;
    private String adminNotes;
    private String rejectionReason;
    private Date createdAt;
    private Date updatedAt;
    private Attendance attendance;

    /** Required empty constructor for Firestore */
    public Booking() {}

    public Booking(String labId, String userId, Date bookingDate, String startTime,
                   String endTime, String purpose, int attendeesCount) {
        this.labId = labId;
        this.userId = userId;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.purpose = purpose;
        this.attendeesCount = attendeesCount;
        this.status = Status.PENDING;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    /** Parcelable Implementation */
    protected Booking(Parcel in) {
        id = in.readString();
        labId = in.readString();
        labName = in.readString();
        userId = in.readString();
        userName = in.readString();
        userEmail = in.readString();
        long bookingDateMillis = in.readLong();
        bookingDate = bookingDateMillis == -1 ? null : new Date(bookingDateMillis);
        startTime = in.readString();
        endTime = in.readString();
        purpose = in.readString();
        attendeesCount = in.readInt();
        status = Status.valueOf(in.readString());
        adminNotes = in.readString();
        rejectionReason = in.readString();
        long createdAtMillis = in.readLong();
        createdAt = createdAtMillis == -1 ? null : new Date(createdAtMillis);
        long updatedAtMillis = in.readLong();
        updatedAt = updatedAtMillis == -1 ? null : new Date(updatedAtMillis);
        attendance = in.readParcelable(Attendance.class.getClassLoader());
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(labId);
        dest.writeString(labName);
        dest.writeString(userId);
        dest.writeString(userName);
        dest.writeString(userEmail);
        dest.writeLong(bookingDate != null ? bookingDate.getTime() : -1);
        dest.writeString(startTime);
        dest.writeString(endTime);
        dest.writeString(purpose);
        dest.writeInt(attendeesCount);
        dest.writeString(status.name());
        dest.writeString(adminNotes);
        dest.writeString(rejectionReason);
        dest.writeLong(createdAt != null ? createdAt.getTime() : -1);
        dest.writeLong(updatedAt != null ? updatedAt.getTime() : -1);
        dest.writeParcelable(attendance, flags);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<Booking> CREATOR = new Creator<Booking>() {
        @Override
        public Booking createFromParcel(Parcel in) {
            return new Booking(in);
        }

        @Override
        public Booking[] newArray(int size) {
            return new Booking[size];
        }
    };

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLabId() { return labId; }
    public void setLabId(String labId) { this.labId = labId; }

    public String getLabName() { return labName; }
    public void setLabName(String labName) { this.labName = labName; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public Date getBookingDate() { return bookingDate; }
    public void setBookingDate(Date bookingDate) { this.bookingDate = bookingDate; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public int getAttendeesCount() { return attendeesCount; }
    public void setAttendeesCount(int attendeesCount) { this.attendeesCount = attendeesCount; }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public Attendance getAttendance() { return attendance; }
    public void setAttendance(Attendance attendance) { this.attendance = attendance; }

    public boolean isPending() { return status == Status.PENDING; }
    public boolean isApproved() { return status == Status.APPROVED; }
    public boolean isRejected() { return status == Status.REJECTED; }
}
