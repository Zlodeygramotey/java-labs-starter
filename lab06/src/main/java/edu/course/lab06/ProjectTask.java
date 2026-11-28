package edu.course.lab06;

import java.util.Objects;

public class ProjectTask {
    private final long id;
    private final String title;
    private final TaskStatus status;
    private final String category;
    private final int effort;

    public ProjectTask(long id, String title, TaskStatus status, String category, int effort) {
        this.id = id;
        this.title = Objects.requireNonNull(title, "title");
        this.status = Objects.requireNonNull(status, "status");
        this.category = Objects.requireNonNull(category, "category");
        this.effort = effort;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public String getCategory() {
        return category;
    }

    public int getEffort() {
        return effort;
    }
}