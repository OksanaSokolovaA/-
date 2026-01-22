package model;

import java.io.*;
import java.nio.file.*;

public class DataManager {
    private static final String DATA_FILE = "kanban_data.dat";
    private static final String BACKUP_FILE = "kanban_backup.dat";
    
    public static void saveKanbanBoard(KanbanBoard board) {
        try {
            // Создаем резервную копию
            if (Files.exists(Paths.get(DATA_FILE))) {
                Files.copy(Paths.get(DATA_FILE), Paths.get(BACKUP_FILE), 
                          StandardCopyOption.REPLACE_EXISTING);
            }
            
            // Сохраняем данные
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream(DATA_FILE))) {
                oos.writeObject(board);
                System.out.println("Данные успешно сохранены");
            }
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении данных: " + e.getMessage());
            e.printStackTrace();
            
            // Восстанавливаем из резервной копии при ошибке
            restoreFromBackup();
        }
    }
    
    public static KanbanBoard loadKanbanBoard() {
        try {
            if (Files.exists(Paths.get(DATA_FILE))) {
                try (ObjectInputStream ois = new ObjectInputStream(
                        new FileInputStream(DATA_FILE))) {
                    KanbanBoard board = (KanbanBoard) ois.readObject();
                    System.out.println("Данные успешно загружены");
                    return board;
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка при загрузке данных: " + e.getMessage());
            
            // Пробуем восстановить из резервной копии
            return restoreFromBackup();
        }
        
        // Если файла нет, возвращаем новую доску
        System.out.println("Файл данных не найден, создана новая доска");
        return new KanbanBoard();
    }
    
    private static KanbanBoard restoreFromBackup() {
        try {
            if (Files.exists(Paths.get(BACKUP_FILE))) {
                try (ObjectInputStream ois = new ObjectInputStream(
                        new FileInputStream(BACKUP_FILE))) {
                    KanbanBoard board = (KanbanBoard) ois.readObject();
                    System.out.println("Данные восстановлены из резервной копии");
                    return board;
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка при восстановлении из резервной копии: " + e.getMessage());
        }
        
        return new KanbanBoard();
    }
    
    public static void deleteDataFile() {
        try {
            Files.deleteIfExists(Paths.get(DATA_FILE));
            Files.deleteIfExists(Paths.get(BACKUP_FILE));
            System.out.println("Файлы данных удалены");
        } catch (IOException e) {
            System.err.println("Ошибка при удалении файлов данных: " + e.getMessage());
        }
    }
}