package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import model.*;

public class MainFrame extends JFrame {
    private KanbanBoard board;
    private JPanel columnsPanel;
    
    public MainFrame() {
        // Загружаем данные из файла
        board = DataManager.loadKanbanBoard();
        initializeUI();
        setupAutoSave();
        
        // Добавляем слушатель закрытия окна для сохранения
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveData();
                super.windowClosing(e);
            }
        });
    }
    
    private void initializeUI() {
        setTitle("Канбан доска - Тайм менеджмент");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        // Создаем меню
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("Файл");
        JMenuItem saveItem = new JMenuItem("Сохранить");
        saveItem.addActionListener(e -> saveData());
        
        JMenuItem clearDataItem = new JMenuItem("Очистить все данные");
        clearDataItem.addActionListener(e -> clearAllData());
        
        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> exitApplication());
        
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(clearDataItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        JMenu taskMenu = new JMenu("Задачи");
        JMenuItem addTaskItem = new JMenuItem("Добавить задачу");
        addTaskItem.addActionListener(e -> showAddTaskDialog());
        
        JMenuItem statsItem = new JMenuItem("Статистика");
        statsItem.addActionListener(e -> showStatisticsDialog());
        
        taskMenu.add(addTaskItem);
        taskMenu.add(statsItem);
        
        JMenu columnMenu = new JMenu("Колонки");
        JMenuItem addColumnItem = new JMenuItem("Добавить колонку");
        addColumnItem.addActionListener(e -> showAddColumnDialog());
        
        columnMenu.add(addColumnItem);
        
        menuBar.add(fileMenu);
        menuBar.add(taskMenu);
        menuBar.add(columnMenu);
        setJMenuBar(menuBar);
        
        // Панель для колонок
        columnsPanel = new JPanel();
        columnsPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        columnsPanel.setBackground(new Color(240, 240, 240));
        
        JScrollPane scrollPane = new JScrollPane(columnsPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        
        add(scrollPane, BorderLayout.CENTER);
        
        // Кнопка добавления колонки внизу
        JButton addColumnButton = new JButton("+ Добавить колонку");
        addColumnButton.addActionListener(e -> showAddColumnDialog());
        add(addColumnButton, BorderLayout.SOUTH);
        
        refreshColumns();
    }
    
    private void showAddTaskDialog() {
        if (board.getColumns().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Сначала создайте колонку!");
            return;
        }
        
        TaskDialog dialog = new TaskDialog(this, board, null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            saveData();
            refreshColumns();
        }
    }
    
    private void showEditTaskDialog(Task task) {
        TaskDialog dialog = new TaskDialog(this, board, task);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            saveData();
            refreshColumns();
        }
    }
    
    private void deleteTask(Task task) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Удалить задачу '" + task.getTitle() + "'?",
            "Подтверждение удаления",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            board.deleteTask(task);
            saveData();
            refreshColumns();
        }
    }
    
    private void showAddColumnDialog() {
        String columnName = JOptionPane.showInputDialog(this, 
            "Введите название колонки:", "Новая колонка", JOptionPane.PLAIN_MESSAGE);
        
        if (columnName != null && !columnName.trim().isEmpty()) {
            board.addColumn(columnName.trim());
            saveData();
            refreshColumns();
        }
    }
    
    private void showStatisticsDialog() {
        StatisticsDialog dialog = new StatisticsDialog(this, board);
        dialog.setVisible(true);
    }
    
    private void refreshColumns() {
        columnsPanel.removeAll();
        
        for (Column column : board.getColumns()) {
            ColumnPanel columnPanel = new ColumnPanel(column);
            
            // Панель заголовка колонки
            JPanel headerPanel = new JPanel(new BorderLayout());
            
            // Название колонки с возможностью редактирования
            JLabel columnNameLabel = new JLabel(column.getName(), SwingConstants.CENTER);
            columnNameLabel.setFont(new Font("Arial", Font.BOLD, 14));
            
            // Кнопка удаления колонки
            JButton deleteColumnButton = new JButton("×");
            deleteColumnButton.setFont(new Font("Arial", Font.BOLD, 12));
            deleteColumnButton.setBackground(Color.RED);
            deleteColumnButton.setForeground(Color.WHITE);
            deleteColumnButton.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            deleteColumnButton.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(MainFrame.this, 
                    "Удалить колонку '" + column.getName() + "' и переместить все задачи в первую колонку?", 
                    "Подтверждение удаления", 
                    JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    board.removeColumn(column);
                    saveData();
                    refreshColumns();
                }
            });
            
            // Кнопка редактирования названия колонки
            JButton editColumnButton = new JButton("✎");
            editColumnButton.setFont(new Font("Arial", Font.PLAIN, 12));
            editColumnButton.setBackground(Color.BLUE);
            editColumnButton.setForeground(Color.WHITE);
            editColumnButton.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            editColumnButton.addActionListener(e -> {
                String newName = JOptionPane.showInputDialog(MainFrame.this,
                    "Введите новое название колонки:",
                    "Редактирование колонки",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    null,
                    column.getName()).toString();
                
                if (newName != null && !newName.trim().isEmpty()) {
                    column.setName(newName.trim());
                    saveData();
                    refreshColumns();
                }
            });
            
            // Панель с кнопками
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
            buttonPanel.add(editColumnButton);
            buttonPanel.add(deleteColumnButton);
            
            headerPanel.add(columnNameLabel, BorderLayout.CENTER);
            headerPanel.add(buttonPanel, BorderLayout.EAST);
            
            // Кнопка добавления задачи
            JButton addTaskButton = new JButton("+ Добавить задачу");
            addTaskButton.addActionListener(e -> {
                TaskDialog dialog = new TaskDialog(MainFrame.this, board, null, column.getId());
                dialog.setVisible(true);
                if (dialog.isConfirmed()) {
                    saveData();
                    refreshColumns();
                }
            });
            
            columnPanel.add(headerPanel, BorderLayout.NORTH);
            columnPanel.add(addTaskButton, BorderLayout.SOUTH);
            
            // Добавляем задачи в колонку
            for (Task task : column.getTasks()) {
                TaskPanel taskPanel = new TaskPanel(task);
                
                // Обработчик двойного клика для редактирования
                taskPanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2) {
                            showEditTaskDialog(task);
                        }
                    }
                });
                
                // Обработчик кнопки удаления задачи
                taskPanel.addDeleteButtonListener(e -> deleteTask(task));
                
                columnPanel.addTaskPanel(taskPanel);
            }
            
            columnsPanel.add(columnPanel);
        }
        
        columnsPanel.revalidate();
        columnsPanel.repaint();
    }
    
    private void saveData() {
        DataManager.saveKanbanBoard(board);
        
    }
    
    private void clearAllData() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Вы уверены, что хотите удалить ВСЕ данные?\nЭто действие нельзя отменить!",
            "Очистка всех данных",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            board = new KanbanBoard();
            DataManager.deleteDataFile();
            refreshColumns();
            JOptionPane.showMessageDialog(this,
                "Все данные успешно удалены!",
                "Очистка завершена",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void exitApplication() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Сохранить изменения перед выходом?",
            "Выход",
            JOptionPane.YES_NO_CANCEL_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            saveData();
            System.exit(0);
        } else if (confirm == JOptionPane.NO_OPTION) {
            System.exit(0);
        }
        // Если CANCEL - ничего не делаем
    }
    
    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
private void setupAutoSave() {
    Timer autoSaveTimer = new Timer(30000, e -> { // Сохранять каждые 30 секунд
        if (!board.getColumns().isEmpty()) {
            DataManager.saveKanbanBoard(board);
            System.out.println("Автосохранение выполнено: " + 
                java.time.LocalDateTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
        }
    });
    autoSaveTimer.start();
}
}