package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class KanbanBoard implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private List<Column> columns;
    private List<Task> allTasks;
    
    public KanbanBoard() {
        columns = new ArrayList<>();
        allTasks = new ArrayList<>();
        
        addColumn("Новые");
        addColumn("В работе");
        addColumn("Выполненные");
    }
    
    public void addColumn(String name) {
        columns.add(new Column(name));
    }
    
    public void removeColumn(Column column) {
        if (!columns.isEmpty() && columns.contains(column)) {
            Column targetColumn = columns.get(0);
            if (targetColumn == column && columns.size() > 1) {
                targetColumn = columns.get(1);
            }
            
            for (Task task : column.getTasks()) {
                targetColumn.addTask(task);
                task.setColumnId(targetColumn.getId());
            }
            
            columns.remove(column);
        }
    }
    
    public List<Column> getColumns() { return columns; }
    
    public Task createTask(String title, LocalDate dueDate, String comment, String columnId) {
        Task task = new Task(title, dueDate, comment);
        allTasks.add(task);
        
        Column column = findColumnById(columnId);
        if (column != null) {
            column.addTask(task);
        }
        
        return task;
    }
    
    public void deleteTask(Task task) {
        allTasks.remove(task);
        for (Column column : columns) {
            column.getTasks().remove(task);
        }
    }
    
    public void moveTaskToColumn(Task task, String targetColumnId) {
        Column sourceColumn = findColumnById(task.getColumnId());
        Column targetColumn = findColumnById(targetColumnId);
        
        if (sourceColumn != null && targetColumn != null) {
            sourceColumn.removeTask(task);
            targetColumn.addTask(task);
        }
    }
    
    private Column findColumnById(String columnId) {
        return columns.stream()
            .filter(c -> c.getId().equals(columnId))
            .findFirst()
            .orElse(null);
    }
    
    public int getTotalTaskCount() {
        return allTasks.size();
    }
    
    public long getCompletedTaskCount() {
        return allTasks.stream().filter(Task::isCompleted).count();
    }
    
    public double getCompletionPercentage() {
        if (allTasks.isEmpty()) return 0.0;
        return (getCompletedTaskCount() * 100.0) / allTasks.size();
    }
    
    public long getOverdueTaskCount(LocalDate startDate, LocalDate endDate) {
        return allTasks.stream()
            .filter(task -> !task.isCompleted())
            .filter(task -> task.getDueDate() != null)
            .filter(task -> task.getDueDate().isBefore(LocalDate.now()))
            .filter(task -> isDateInRange(task.getDueDate(), startDate, endDate))
            .count();
    }
    
    public long getTasksWithChangedDateCount(LocalDate startDate, LocalDate endDate) {
        return allTasks.stream()
            .filter(Task::isDateChanged)
            .filter(task -> isDateInRange(task.getOriginalDueDate(), startDate, endDate) ||
                           isDateInRange(task.getDueDate(), startDate, endDate))
            .count();
    }
    
    private boolean isDateInRange(LocalDate date, LocalDate startDate, LocalDate endDate) {
        if (date == null) return false;
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }
    
    public List<Task> getAllTasks() {
        return new ArrayList<>(allTasks);
    }
}