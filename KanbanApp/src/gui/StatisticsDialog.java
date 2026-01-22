package gui;

import model.*;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class StatisticsDialog extends JDialog {
    private KanbanBoard board;
    
    private JSpinner startDateSpinner;
    private JSpinner endDateSpinner;
    private JLabel totalTasksLabel;
    private JLabel completedPercentageLabel;
    private JLabel overdueTasksLabel;
    private JLabel changedDateTasksLabel;
    
    public StatisticsDialog(Frame parent, KanbanBoard board) {
        super(parent, "Статистика задач", true);
        this.board = board;
        initializeUI();
        updateStatistics();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setSize(500, 400);
        setLocationRelativeTo(getParent());
        
        JPanel controlPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        
        controlPanel.add(new JLabel("Период с:"));
        startDateSpinner = new JSpinner(new SpinnerDateModel());
        startDateSpinner.setEditor(new JSpinner.DateEditor(startDateSpinner, "dd.MM.yyyy"));
        controlPanel.add(startDateSpinner);
        
        controlPanel.add(new JLabel("по:"));
        endDateSpinner = new JSpinner(new SpinnerDateModel());
        endDateSpinner.setEditor(new JSpinner.DateEditor(endDateSpinner, "dd.MM.yyyy"));
        controlPanel.add(endDateSpinner);
        
        JButton updateButton = new JButton("Обновить статистику");
        updateButton.addActionListener(e -> updateStatistics());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(updateButton);
        
        JPanel statsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        totalTasksLabel = new JLabel("Всего задач: ");
        totalTasksLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        completedPercentageLabel = new JLabel("Выполнено: ");
        completedPercentageLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        overdueTasksLabel = new JLabel("Просрочено: ");
        overdueTasksLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        changedDateTasksLabel = new JLabel("С перенесенным сроком: ");
        changedDateTasksLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        statsPanel.add(totalTasksLabel);
        statsPanel.add(completedPercentageLabel);
        statsPanel.add(overdueTasksLabel);
        statsPanel.add(changedDateTasksLabel);
        
        add(controlPanel, BorderLayout.NORTH);
        add(statsPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void updateStatistics() {
        LocalDate startDate = ((java.util.Date) startDateSpinner.getValue()).toInstant()
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate();
        
        LocalDate endDate = ((java.util.Date) endDateSpinner.getValue()).toInstant()
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate();
        
        int totalTasks = board.getTotalTaskCount();
        double completionPercentage = board.getCompletionPercentage();
        long overdueTasks = board.getOverdueTaskCount(startDate, endDate);
        long changedDateTasks = board.getTasksWithChangedDateCount(startDate, endDate);
        
        totalTasksLabel.setText("Всего задач: " + totalTasks);
        completedPercentageLabel.setText(String.format("Выполнено: %.1f%%", completionPercentage));
        overdueTasksLabel.setText("Просрочено: " + overdueTasks);
        changedDateTasksLabel.setText("С перенесенным сроком: " + changedDateTasks);
    }
}