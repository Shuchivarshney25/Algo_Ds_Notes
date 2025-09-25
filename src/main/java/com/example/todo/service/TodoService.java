package com.example.todo.service;

import com.example.todo.model.*;

import java.util.*;

/**
 * In-memory TODO service (Java 7) implementing add/update/remove/complete, activity log, and stats.
 */
public class TodoService {
    private final Map<String, Task> idToTask = new LinkedHashMap<String, Task>();
    private final List<ActivityLogEntry> activityLog = new ArrayList<ActivityLogEntry>();

    public synchronized Task addTask(Task task) {
        if (task == null) throw new IllegalArgumentException("task required");
        if (idToTask.containsKey(task.getId())) {
            throw new IllegalStateException("Task id already exists: " + task.getId());
        }
        idToTask.put(task.getId(), task);
        record(ActivityType.ADD, task.getId(), "Added task '" + task.getTitle() + "'");
        return task;
    }

    public synchronized Task updateTask(String id, Update updater) {
        Task task = requireTask(id);
        Task before = cloneTask(task);
        updater.apply(task);
        record(ActivityType.UPDATE, id, diffSummary(before, task));
        return task;
    }

    public synchronized Task completeTask(String id) {
        Task task = requireTask(id);
        task.setStatus(TaskStatus.COMPLETED);
        idToTask.remove(id);
        record(ActivityType.COMPLETE, id, "Completed and removed '" + task.getTitle() + "'");
        return task;
    }

    public synchronized Task removeTask(String id) {
        Task task = requireTask(id);
        idToTask.remove(id);
        record(ActivityType.REMOVE, id, "Removed '" + task.getTitle() + "'");
        return task;
    }

    public synchronized List<Task> listVisibleTasks(Date at) {
        List<Task> result = new ArrayList<Task>();
        for (Task t : idToTask.values()) {
            if (t.isVisibleAt(at)) {
                result.add(t);
            }
        }
        return result;
    }

    public synchronized List<ActivityLogEntry> getActivity(Date from, Date to) {
        List<ActivityLogEntry> result = new ArrayList<ActivityLogEntry>();
        for (ActivityLogEntry e : activityLog) {
            Date ts = e.getTimestamp();
            if ((from == null || !ts.before(from)) && (to == null || !ts.after(to))) {
                result.add(e);
            }
        }
        return result;
    }

    public synchronized Stats getStats(Date from, Date to) {
        Stats stats = new Stats();
        for (ActivityLogEntry e : getActivity(from, to)) {
            if (e.getType() == ActivityType.ADD) stats.incrementAdded();
            if (e.getType() == ActivityType.COMPLETE) stats.incrementCompleted();
        }
        // spilled over: tasks that were due within window and not completed by due time
        Date now = new Date();
        for (Task t : idToTask.values()) {
            Date due = t.getDueAt();
            if (due != null && (from == null || !due.before(from)) && (to == null || !due.after(to))) {
                if (t.getStatus() != TaskStatus.COMPLETED && due.before(now)) {
                    stats.incrementSpilledOver();
                }
            }
        }
        return stats;
    }

    private void record(ActivityType type, String taskId, String description) {
        activityLog.add(new ActivityLogEntry(new Date(), type, taskId, description));
    }

    private Task requireTask(String id) {
        Task task = idToTask.get(id);
        if (task == null) throw new NoSuchElementException("No task: " + id);
        return task;
    }

    private Task cloneTask(Task t) {
        Task copy = new Task(t.getId(), t.getTitle());
        copy.setDescription(t.getDescription());
        copy.setCreatedAt(t.getCreatedAt());
        copy.setDueAt(t.getDueAt());
        copy.setAppearsAt(t.getAppearsAt());
        copy.setTags(t.getTags());
        copy.setStatus(t.getStatus());
        return copy;
    }

    private String diffSummary(Task before, Task after) {
        List<String> diffs = new ArrayList<String>();
        if (!safeEq(before.getTitle(), after.getTitle())) diffs.add("title");
        if (!safeEq(before.getDescription(), after.getDescription())) diffs.add("description");
        if (!safeEq(before.getDueAt(), after.getDueAt())) diffs.add("dueAt");
        if (!safeEq(before.getAppearsAt(), after.getAppearsAt())) diffs.add("appearsAt");
        if (!before.getTags().equals(after.getTags())) diffs.add("tags");
        if (!safeEq(before.getStatus(), after.getStatus())) diffs.add("status");
        if (diffs.isEmpty()) return "No changes";
        return "Updated " + diffs.toString();
    }

    private boolean safeEq(Object a, Object b) { return a == null ? b == null : a.equals(b); }

    // Updater functional interface replacement for Java 7 (simple strategy interface)
    public static interface Update {
        void apply(Task task);
    }
}

