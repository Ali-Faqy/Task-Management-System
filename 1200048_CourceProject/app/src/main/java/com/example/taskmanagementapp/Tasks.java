package com.example.taskmanagementapp;

public class Tasks {
    private String title;
    private  String description;
    private String dueDate;
    private String dueTime;
    private String priorityLevel;
    private boolean completionStatus;
    private boolean reminder;

    public Tasks() {
    }

    public Tasks(String title, String description, String dueDate, String dueTime, String priorityLevel, boolean completionStatus, boolean reminder) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.dueTime = dueTime;
        this.priorityLevel = priorityLevel;
        this.completionStatus = completionStatus;
        this.reminder = reminder;
    }


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public String getDueTime() {
        return dueTime;
    }

    public void setDueTime(String dueTime) {
        this.dueTime = dueTime;
    }

    public String getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(String priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    public boolean isCompletionStatus() {
        return completionStatus;
    }

    public void setCompletionStatus(boolean completionStatus) {
        this.completionStatus = completionStatus;
    }

    public boolean isReminder() {
        return reminder;
    }

    public void setReminder(boolean reminder) {
        this.reminder = reminder;
    }

    @Override
    public String toString() {
        return "Tasks{" +
                "title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", dueDate='" + dueDate + '\'' +
                ", dueTime='" + dueTime + '\'' +
                ", priorityLevel='" + priorityLevel + '\'' +
                ", completionStatus=" + completionStatus +
                ", reminder=" + reminder +
                '}';
    }
}
