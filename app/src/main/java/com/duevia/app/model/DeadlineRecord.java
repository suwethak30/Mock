package com.duevia.app.model;

public class DeadlineRecord {

    public static final String STATUS_UPCOMING = "UPCOMING";
    public static final String STATUS_DUE_TODAY = "DUE_TODAY";
    public static final String STATUS_DUE_SOON = "DUE_SOON";
    public static final String STATUS_OVERDUE = "OVERDUE";
    public static final String STATUS_PAID = "PAID";

    private long id;
    private String title;
    private String category;
    private String description;
    private String dueDate;
    private String priority;
    private String notes;
    private String status;

    public DeadlineRecord(
            long id,
            String title,
            String category,
            String description,
            String dueDate,
            String priority,
            String notes,
            String status
    ) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.notes = notes;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
