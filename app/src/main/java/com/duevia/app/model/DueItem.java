package com.duevia.app.model;

public class DueItem {

    public enum Status {
        UPCOMING,
        DUE_SOON,
        OVERDUE,
        PAID
    }

    private final String title;
    private final String dueDateLabel;
    private final String amount;
    private final Status status;
    private final int iconResId;

    public DueItem(String title, String dueDateLabel, String amount, Status status, int iconResId) {
        this.title = title;
        this.dueDateLabel = dueDateLabel;
        this.amount = amount;
        this.status = status;
        this.iconResId = iconResId;
    }

    public String getTitle() {
        return title;
    }

    public String getDueDateLabel() {
        return dueDateLabel;
    }

    public String getAmount() {
        return amount;
    }

    public Status getStatus() {
        return status;
    }

    public int getIconResId() {
        return iconResId;
    }
}
