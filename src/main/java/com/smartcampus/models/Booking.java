package com.smartcampus.models;

import java.time.LocalDateTime;

public class Booking {
    private final int id;
    private final int userId;
    private final int resourceId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final String status;

    public Booking(int id, int userId, int resourceId, LocalDateTime startTime,
                   LocalDateTime endTime, String status) {
        this.id = id;
        this.userId = userId;
        this.resourceId = resourceId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public int getResourceId() {
        return resourceId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }
}

