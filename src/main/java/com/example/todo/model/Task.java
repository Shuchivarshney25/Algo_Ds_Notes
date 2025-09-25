package com.example.todo.model;

import java.util.*;

/**
 * Represents a TODO task with optional deadline, tags, and scheduled appearance date.
 * Java 7 compatible, in-memory domain model.
 */
public class Task {
    private final String id; // immutable id
    private String title;
    private String description;
    private Date createdAt;
    private Date dueAt; // nullable
    private Date appearsAt; // nullable; when set in the future, task becomes visible later
    private Set<String> tags; // normalized to lowercase
    private TaskStatus status;

    public Task(String id, String title) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("id is required");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("title is required");
        }
        this.id = id;
        this.title = title;
        this.description = "";
        this.createdAt = new Date();
        this.dueAt = null;
        this.appearsAt = null;
        this.tags = new LinkedHashSet<String>();
        this.status = TaskStatus.PENDING;
    }

    public String getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("title is required");
        }
        this.title = title;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description == null ? "" : description; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt == null ? new Date() : new Date(createdAt.getTime()); }

    public Date getDueAt() { return dueAt == null ? null : new Date(dueAt.getTime()); }
    public void setDueAt(Date dueAt) { this.dueAt = dueAt == null ? null : new Date(dueAt.getTime()); }

    public Date getAppearsAt() { return appearsAt == null ? null : new Date(appearsAt.getTime()); }
    public void setAppearsAt(Date appearsAt) { this.appearsAt = appearsAt == null ? null : new Date(appearsAt.getTime()); }

    public Set<String> getTags() { return new LinkedHashSet<String>(tags); }
    public void setTags(Collection<String> tags) {
        this.tags.clear();
        if (tags != null) {
            for (String t : tags) {
                if (t != null) {
                    this.tags.add(t.trim().toLowerCase());
                }
            }
        }
    }

    public void addTag(String tag) {
        if (tag != null) {
            this.tags.add(tag.trim().toLowerCase());
        }
    }

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status == null ? TaskStatus.PENDING : status; }

    public boolean isVisibleAt(Date instant) {
        if (instant == null) instant = new Date();
        return appearsAt == null || !appearsAt.after(instant);
    }

    public boolean isOverdueAt(Date instant) {
        if (dueAt == null) return false;
        if (instant == null) instant = new Date();
        return dueAt.before(instant) && status != TaskStatus.COMPLETED;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", status=" + status +
                ", dueAt=" + dueAt +
                ", appearsAt=" + appearsAt +
                ", tags=" + tags +
                '}';
    }
}

