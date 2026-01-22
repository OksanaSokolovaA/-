package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Task implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String title;
    private LocalDate creationDate;
    private LocalDate dueDate;
    private String comment;
    private boolean completed;
    private LocalDate originalDueDate;
    private String columnId;
    
    public Task(String title, LocalDate dueDate, String comment) {
        this.id = generateId();
        this.title = title;
        this.creationDate = LocalDate.now();
        this.dueDate = dueDate;
        this.originalDueDate = dueDate;
        this.comment = comment;
        this.completed = false;
    }
    
    private String generateId() {
        return "TASK_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }
    
    public String getId() { return id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public LocalDate getCreationDate() { return creationDate; }
    
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { 
        if (this.originalDueDate == null) {
            this.originalDueDate = this.dueDate;
        }
        this.dueDate = dueDate; 
    }
    
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    
    public String getColumnId() { return columnId; }
    public void setColumnId(String columnId) { this.columnId = columnId; }
    
    public LocalDate getOriginalDueDate() { return originalDueDate; }
    
    public boolean isOverdue() {
        return !completed && dueDate.isBefore(LocalDate.now());
    }
    
    public boolean isDateChanged() {
        return originalDueDate != null && !originalDueDate.equals(dueDate);
    }
    
    public long getDaysOverdue() {
        if (!isOverdue()) return 0;
        return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }
}