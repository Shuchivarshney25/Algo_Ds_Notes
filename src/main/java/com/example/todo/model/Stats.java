package com.example.todo.model;

/** Aggregated statistics for a period */
public class Stats {
    private int tasksAdded;
    private int tasksCompleted;
    private int tasksSpilledOver;

    public int getTasksAdded() { return tasksAdded; }
    public void incrementAdded() { this.tasksAdded++; }

    public int getTasksCompleted() { return tasksCompleted; }
    public void incrementCompleted() { this.tasksCompleted++; }

    public int getTasksSpilledOver() { return tasksSpilledOver; }
    public void incrementSpilledOver() { this.tasksSpilledOver++; }

    @Override
    public String toString() {
        return "Stats{" +
                "added=" + tasksAdded +
                ", completed=" + tasksCompleted +
                ", spilledOver=" + tasksSpilledOver +
                '}';
    }
}

