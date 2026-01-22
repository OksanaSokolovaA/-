package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Column implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private List<Task> tasks;
    
    public Column(String name) { 
        this.id = generateId();
        this.name = name;
        this.tasks = new ArrayList<>();
    }
    
    private String generateId() {
        return "COL_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }
    
    public String getId() { return id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public List<Task> getTasks() { return tasks; }
    
    public void addTask(Task task) {
        task.setColumnId(this.id);
        tasks.add(task);
    }
    
    public void removeTask(Task task) {
        tasks.remove(task);
    }
    
    public void moveTask(Task task, int newIndex) {
        tasks.remove(task);
        tasks.add(newIndex, task);
    }
}