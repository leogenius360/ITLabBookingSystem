package com.testlab.itlabbookingsystem.models;

import android.os.Parcel;
import android.os.Parcelable;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class Lab implements Parcelable, Serializable {
    private String id;
    private String name;
    private String description;
    private int capacity;
    private String imageUrl;
    private boolean isActive;
    private List<String> resources;
    private List<String> rules;
    private Map<String, DaySchedule> availability;
    private int availableSlots; // Current available slots
    private Long createdAt;  // Changed from long to Long
    private Long updatedAt;  // Changed from long to Long

    // Default constructor required for Firestore
    public Lab() {
        this.isActive = true;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    // Constructor with required fields
    public Lab(String name, String description, int capacity) {
        this();
        this.name = name;
        this.description = description;
        this.capacity = capacity;
        this.availableSlots = capacity; // Initially all slots are available
    }

    // Parcelable constructor
    protected Lab(Parcel in) {
        id = in.readString();
        name = in.readString();
        description = in.readString();
        capacity = in.readInt();
        imageUrl = in.readString();
        isActive = in.readByte() != 0;
        resources = in.createStringArrayList();
        rules = in.createStringArrayList();
        availableSlots = in.readInt();
        if (in.readByte() == 0) {
            createdAt = null;
        } else {
            createdAt = in.readLong();
        }
        if (in.readByte() == 0) {
            updatedAt = null;
        } else {
            updatedAt = in.readLong();
        }
        // Note: availability Map is complex to serialize, handle separately if needed
    }

    public static final Creator<Lab> CREATOR = new Creator<Lab>() {
        @Override
        public Lab createFromParcel(Parcel in) {
            return new Lab(in);
        }

        @Override
        public Lab[] newArray(int size) {
            return new Lab[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(name);
        dest.writeString(description);
        dest.writeInt(capacity);
        dest.writeString(imageUrl);
        dest.writeByte((byte) (isActive ? 1 : 0));
        dest.writeStringList(resources);
        dest.writeStringList(rules);
        dest.writeInt(availableSlots);
        if (createdAt == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeLong(createdAt);
        }
        if (updatedAt == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeLong(updatedAt);
        }
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = System.currentTimeMillis();
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        this.updatedAt = System.currentTimeMillis();
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
        this.updatedAt = System.currentTimeMillis();
    }

    public List<String> getResources() {
        return resources;
    }

    public void setResources(List<String> resources) {
        this.resources = resources;
        this.updatedAt = System.currentTimeMillis();
    }

    public List<String> getRules() {
        return rules;
    }

    public void setRules(List<String> rules) {
        this.rules = rules;
        this.updatedAt = System.currentTimeMillis();
    }

    public Map<String, DaySchedule> getAvailability() {
        return availability;
    }

    public void setAvailability(Map<String, DaySchedule> availability) {
        this.availability = availability;
        this.updatedAt = System.currentTimeMillis();
    }

    public int getAvailableSlots() {
        return availableSlots;
    }

    public void setAvailableSlots(int availableSlots) {
        this.availableSlots = availableSlots;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {  // Changed parameter type to Long
        this.createdAt = createdAt;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Long updatedAt) {  // Changed parameter type to Long
        this.updatedAt = updatedAt;
    }

    // Helper methods
    public boolean hasResources() {
        return resources != null && !resources.isEmpty();
    }

    public boolean hasRules() {
        return rules != null && !rules.isEmpty();
    }

    public boolean isAvailableOnDay(String day) {
        if (availability == null) return false;
        DaySchedule schedule = availability.get(day.toLowerCase());
        return schedule != null && schedule.isAvailable();
    }

    // Helper methods for safe timestamp access
    public long getCreatedAtSafe() {
        return createdAt != null ? createdAt : 0L;
    }

    public long getUpdatedAtSafe() {
        return updatedAt != null ? updatedAt : 0L;
    }

    // Inner class for day schedule
    public static class DaySchedule implements Parcelable, Serializable {
        private boolean available;
        private String startTime;
        private String endTime;
        private List<String> breaks; // Break periods during the day
        private String opensAt;
        private String closesAt;
        private boolean open;

        public DaySchedule() {
            this.available = false;
        }

        public DaySchedule(boolean available, String startTime, String endTime) {
            this.available = available;
            this.startTime = startTime;
            this.endTime = endTime;
        }

        // Parcelable constructor
        protected DaySchedule(Parcel in) {
            available = in.readByte() != 0;
            startTime = in.readString();
            endTime = in.readString();
            breaks = in.createStringArrayList();
            opensAt = in.readString();
            closesAt = in.readString();
            open = in.readByte() != 0;
        }

        public static final Creator<DaySchedule> CREATOR = new Creator<DaySchedule>() {
            @Override
            public DaySchedule createFromParcel(Parcel in) {
                return new DaySchedule(in);
            }

            @Override
            public DaySchedule[] newArray(int size) {
                return new DaySchedule[size];
            }
        };

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeByte((byte) (available ? 1 : 0));
            dest.writeString(startTime);
            dest.writeString(endTime);
            dest.writeStringList(breaks);
            dest.writeString(opensAt);
            dest.writeString(closesAt);
            dest.writeByte((byte) (open ? 1 : 0));
        }

        // Getters and Setters
        public boolean isAvailable() {
            return available;
        }

        public void setAvailable(boolean available) {
            this.available = available;
        }

        public String getStartTime() {
            return startTime;
        }

        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }

        public String getEndTime() {
            return endTime;
        }

        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }

        public List<String> getBreaks() {
            return breaks;
        }

        public void setBreaks(List<String> breaks) {
            this.breaks = breaks;
        }

        // Additional getters/setters for Firestore fields
        public String getOpensAt() {
            return opensAt;
        }

        public void setOpensAt(String opensAt) {
            this.opensAt = opensAt;
        }

        public String getClosesAt() {
            return closesAt;
        }

        public void setClosesAt(String closesAt) {
            this.closesAt = closesAt;
        }

        public boolean isOpen() {
            return open;
        }

        public void setOpen(boolean open) {
            this.open = open;
        }

        public boolean isValidTimeRange() {
            return available && startTime != null && endTime != null
                    && !startTime.isEmpty() && !endTime.isEmpty();
        }
    }
}