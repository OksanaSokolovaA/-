package gui;

import model.*;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class TaskDialog extends JDialog {
    private KanbanBoard board;
    private Task task;
    private String columnId;
    private boolean confirmed = false;
    
    private JTextField titleField;
    private JTextArea commentArea;
    private JSpinner dueDateSpinner;
    private JCheckBox completedCheckbox;
    private JComboBox<String> columnComboBox;
    
    public TaskDialog(Frame parent, KanbanBoard board, Task task) {
        this(parent, board, task, null);
    }
    
    public TaskDialog(Frame parent, KanbanBoard board, Task task, String columnId) {
        super(parent, task == null ? "Новая задача" : "Редактировать задачу", true);
        this.board = board;
        this.task = task;
        this.columnId = columnId;
        initializeUI();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setSize(400, 500);
        setLocationRelativeTo(getParent());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Название:"), gbc);
        
        titleField = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(titleField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Срок выполнения:"), gbc);
        
        SpinnerDateModel dateModel = new SpinnerDateModel();
        dueDateSpinner = new JSpinner(dateModel);
        dueDateSpinner.setEditor(new JSpinner.DateEditor(dueDateSpinner, "dd.MM.yyyy"));
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 2;
        formPanel.add(dueDateSpinner, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Колонка:"), gbc);
        
        columnComboBox = new JComboBox<>();
        for (Column column : board.getColumns()) {
            columnComboBox.addItem(column.getName());
        }
        gbc.gridx = 1; gbc.gridy = 2; gbc.gridwidth = 2;
        formPanel.add(columnComboBox, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Статус:"), gbc);
        
        completedCheckbox = new JCheckBox("Выполнена");
        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 2;
        formPanel.add(completedCheckbox, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Комментарий:"), gbc);
        
        commentArea = new JTextArea(5, 20);
        JScrollPane scrollPane = new JScrollPane(commentArea);
        gbc.gridx = 1; gbc.gridy = 4; gbc.gridwidth = 2; gbc.gridheight = 2;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(scrollPane, gbc);
        
        add(formPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Отмена");
        
        okButton.addActionListener(e -> saveTask());
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        if (task != null) {
            titleField.setText(task.getTitle());
            commentArea.setText(task.getComment());
            completedCheckbox.setSelected(task.isCompleted());
            
            for (int i = 0; i < columnComboBox.getItemCount(); i++) {
                if (board.getColumns().get(i).getId().equals(task.getColumnId())) {
                    columnComboBox.setSelectedIndex(i);
                    break;
                }
            }
        } else if (columnId != null) {
            for (int i = 0; i < board.getColumns().size(); i++) {
                if (board.getColumns().get(i).getId().equals(columnId)) {
                    columnComboBox.setSelectedIndex(i);
                    break;
                }
            }
        }
    }
    
    private void saveTask() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите название задачи!", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        LocalDate dueDate = ((java.util.Date) dueDateSpinner.getValue()).toInstant()
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate();
        
        String comment = commentArea.getText().trim();
        boolean completed = completedCheckbox.isSelected();
        int selectedColumnIndex = columnComboBox.getSelectedIndex();
        Column selectedColumn = board.getColumns().get(selectedColumnIndex);
        
        if (task == null) {
            task = board.createTask(title, dueDate, comment, selectedColumn.getId());
        } else {
            task.setTitle(title);
            task.setDueDate(dueDate);
            task.setComment(comment);
            task.setCompleted(completed);
            
            if (!task.getColumnId().equals(selectedColumn.getId())) {
                board.moveTaskToColumn(task, selectedColumn.getId());
            }
        }
        
        confirmed = true;
        dispose();
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
}