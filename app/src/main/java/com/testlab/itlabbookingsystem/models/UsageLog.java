package com.testlab.itlabbookingsystem.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

public class UsageLog implements Parcelable, Serializable {
    private String id;
    private String bookingId;
    private String labId;
    private String userId;
    private String action;
    private String resourceUsed;
    private Map<String, Object> metadata;
    private Date timestamp;

    public UsageLog() {}

    public UsageLog(String bookingId, String labId, String userId, String action) {
        this.bookingId = bookingId;
        this.labId = labId;
        this.userId = userId;
        this.action = action;
        this.timestamp = new Date();
    }

    protected UsageLog(Parcel in) {
        id = in.readString();
        bookingId = in.readString();
        labId = in.readString();
        userId = in.readString();
        action = in.readString();
        resourceUsed = in.readString();
        metadata = in.readHashMap(Object.class.getClassLoader());
        long tsMillis = in.readLong();
        timestamp = tsMillis == -1 ? null : new Date(tsMillis);
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(bookingId);
        dest.writeString(labId);
        dest.writeString(userId);
        dest.writeString(action);
        dest.writeString(resourceUsed);
        dest.writeMap(metadata);
        dest.writeLong(timestamp != null ? timestamp.getTime() : -1);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<UsageLog> CREATOR = new Creator<UsageLog>() {
        @Override
        public UsageLog createFromParcel(Parcel in) {
            return new UsageLog(in);
        }

        @Override
        public UsageLog[] newArray(int size) {
            return new UsageLog[size];
        }
    };

    // Getters & setters...
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public String getLabId() { return labId; }
    public void setLabId(String labId) { this.labId = labId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getResourceUsed() { return resourceUsed; }
    public void setResourceUsed(String resourceUsed) { this.resourceUsed = resourceUsed; }
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}
