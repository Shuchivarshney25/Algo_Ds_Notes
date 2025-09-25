package com.example.todo;

import com.example.todo.model.Task;
import com.example.todo.model.TaskStatus;
import com.example.todo.model.ActivityLogEntry;
import com.example.todo.model.Stats;
import com.example.todo.service.TodoService;
import com.example.todo.util.DateUtils;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        TodoService service = new TodoService();

        // Create tasks
        Task t1 = new Task("1", "Finish LLD document");
        t1.setDescription("Prepare LLD and HLD for interview");
        t1.setDueAt(DateUtils.parse("2025-09-26 18:00"));
        t1.addTag("work");
        t1.addTag("interview");
        service.addTask(t1);

        Task t2 = new Task("2", "Buy groceries");
        t2.setDueAt(DateUtils.parse("2025-09-25 20:00"));
        t2.addTag("home");
        service.addTask(t2);

        Task t3 = new Task("3", "Schedule dentist appointment");
        t3.setAppearsAt(DateUtils.parse("2025-09-28 09:00")); // future visible
        t3.addTag("health");
        service.addTask(t3);

        // Modify a task
        service.updateTask("2", new TodoService.Update() {
            public void apply(Task task) {
                task.setDescription("Buy milk, eggs, bread");
                task.addTag("urgent");
            }
        });

        // Complete a task (auto-removed)
        service.completeTask("2");

        // List visible tasks now
        System.out.println("Visible tasks now:");
        for (Task t : service.listVisibleTasks(new Date())) {
            System.out.println(" - " + t);
        }

        // Activity log for today
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date startOfDay = cal.getTime();

        List<ActivityLogEntry> entries = service.getActivity(startOfDay, new Date());
        System.out.println("\nActivity log today:");
        for (ActivityLogEntry e : entries) {
            System.out.println(" * [" + e.getType() + "] " + e.getDescription());
        }

        // Stats for today
        Stats stats = service.getStats(startOfDay, new Date());
        System.out.println("\nStats today: " + stats);
    }
}

