package gui;

import model.Task;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class TaskPanel extends JPanel {
    private Task task;
    private JButton deleteButton;
    
    public TaskPanel(Task task) {
        this.task = task;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        setBackground(task.isCompleted() ? new Color(220, 255, 220) : 
                     task.isOverdue() ? new Color(255, 220, 220) : Color.WHITE);
        setPreferredSize(new Dimension(280, 120));
        
        // Панель с заголовком и кнопкой удаления
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // Заголовок
        JLabel titleLabel = new JLabel("<html><b>" + task.getTitle() + "</b></html>");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Кнопка удаления
        deleteButton = new JButton("×");
        deleteButton.setFont(new Font("Arial", Font.BOLD, 12));
        deleteButton.setBackground(new Color(255, 200, 200));
        deleteButton.setForeground(Color.RED);
        deleteButton.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        deleteButton.setFocusPainted(false);
        deleteButton.setToolTipText("Удалить задачу");
        
        topPanel.add(titleLabel, BorderLayout.CENTER);
        topPanel.add(deleteButton, BorderLayout.EAST);
        
        // Дата
        String dueDateText = task.getDueDate() != null ? 
            task.getDueDate().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")) : "Нет срока";
        
        JLabel dateLabel = new JLabel(dueDateText);
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        dateLabel.setForeground(task.isOverdue() && !task.isCompleted() ? Color.RED : Color.DARK_GRAY);
        
        // Статус
        JLabel statusLabel = new JLabel(task.isCompleted() ? "✓ Выполнена" : "В работе");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        
        JPanel middlePanel = new JPanel(new BorderLayout());
        middlePanel.add(dateLabel, BorderLayout.WEST);
        middlePanel.add(statusLabel, BorderLayout.EAST);
        
        // Комментарий (урезанный)
        String shortComment = task.getComment().length() > 50 ? 
            task.getComment().substring(0, 47) + "..." : task.getComment();
        JLabel commentLabel = new JLabel("<html><i>" + shortComment + "</i></html>");
        commentLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Добавляем все компоненты
        add(topPanel, BorderLayout.NORTH);
        add(middlePanel, BorderLayout.CENTER);
        add(commentLabel, BorderLayout.SOUTH);
        
        // Подсказка при наведении
        String tooltip = "<html><b>" + task.getTitle() + "</b><br>" +
                        "Создана: " + task.getCreationDate().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")) + "<br>" +
                        "Срок: " + dueDateText + "<br>" +
                        "Статус: " + (task.isCompleted() ? "Выполнена" : "В работе") + "<br>" +
                        "Комментарий: " + task.getComment() + "</html>";
        setToolTipText(tooltip);
    }
    
    public void addDeleteButtonListener(ActionListener listener) {
        deleteButton.addActionListener(listener);
    }
    
    public Task getTask() {
        return task;
    }
}