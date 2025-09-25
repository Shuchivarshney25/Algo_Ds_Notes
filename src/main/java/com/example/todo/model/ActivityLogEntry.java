package com.example.todo.model;

import java.util.Date;

/** In-memory activity log entry describing a change to a task. */
public class ActivityLogEntry {
    private final Date timestamp;
    private final ActivityType type;
    private final String taskId;
    private final String description;

    public ActivityLogEntry(Date timestamp, ActivityType type, String taskId, String description) {
        this.timestamp = timestamp == null ? new Date() : new Date(timestamp.getTime());
        this.type = type;
        this.taskId = taskId;
        this.description = description;
    }

    public Date getTimestamp() { return new Date(timestamp.getTime()); }
    public ActivityType getType() { return type; }
    public String getTaskId() { return taskId; }
    public String getDescription() { return description; }
}

