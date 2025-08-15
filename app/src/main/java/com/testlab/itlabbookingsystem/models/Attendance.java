package com.testlab.itlabbookingsystem.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.util.Date;

public class Attendance implements Parcelable, Serializable {
    private Date signInTime;
    private Date signOutTime;
    private boolean isPresent;
    private String notes;

    /** Required empty constructor for Firestore */
    public Attendance() {}

    public Attendance(Date signInTime) {
        this.signInTime = signInTime;
        this.isPresent = true;
    }

    /** Parcelable constructor */
    protected Attendance(Parcel in) {
        long signInMillis = in.readLong();
        signInTime = signInMillis == -1 ? null : new Date(signInMillis);

        long signOutMillis = in.readLong();
        signOutTime = signOutMillis == -1 ? null : new Date(signOutMillis);

        isPresent = in.readByte() != 0;
        notes = in.readString();
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeLong(signInTime != null ? signInTime.getTime() : -1);
        dest.writeLong(signOutTime != null ? signOutTime.getTime() : -1);
        dest.writeByte((byte) (isPresent ? 1 : 0));
        dest.writeString(notes);
    }

    @Override
    public int describeContents() { return 0; }

    public static final Creator<Attendance> CREATOR = new Creator<Attendance>() {
        @Override
        public Attendance createFromParcel(Parcel in) {
            return new Attendance(in);
        }

        @Override
        public Attendance[] newArray(int size) {
            return new Attendance[size];
        }
    };

    // Getters and Setters
    public Date getSignInTime() { return signInTime; }
    public void setSignInTime(Date signInTime) { this.signInTime = signInTime; }

    public Date getSignOutTime() { return signOutTime; }
    public void setSignOutTime(Date signOutTime) { this.signOutTime = signOutTime; }

    public boolean isPresent() { return isPresent; }
    public void setPresent(boolean present) { isPresent = present; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    /** Utility method: duration in minutes */
    public long getDurationMinutes() {
        if (signInTime != null && signOutTime != null) {
            return (signOutTime.getTime() - signInTime.getTime()) / (1000 * 60);
        }
        return 0;
    }
}
