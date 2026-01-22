package gui;

import model.Column;
import javax.swing.*;
import java.awt.*;

public class ColumnPanel extends JPanel {
    private Column column;
    private JPanel tasksPanel;
    
    public ColumnPanel(Column column) {
        this.column = column;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(300, 600));
        
        tasksPanel = new JPanel();
        tasksPanel.setLayout(new BoxLayout(tasksPanel, BoxLayout.Y_AXIS));
        tasksPanel.setBackground(new Color(250, 250, 250));
        
        JScrollPane scrollPane = new JScrollPane(tasksPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        add(scrollPane, BorderLayout.CENTER);
    }
    
    public void addTaskPanel(JPanel taskPanel) {
        tasksPanel.add(taskPanel);
        tasksPanel.add(Box.createRigidArea(new Dimension(0, 5)));
    }
    
    public Column getColumn() {
        return column;
    }
}