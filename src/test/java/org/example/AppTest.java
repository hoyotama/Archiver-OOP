package org.example;

import java.nio.file.*;

public class AppTest {
    public static void main(String[] args) throws Exception {
        Path zip = Paths.get("backup.zip");
        Path file = Paths.get("todo.txt");

        // создаём файл если его нет
        if (!Files.exists(file)) {
            Files.writeString(file, "This is a todo file");
        }

        // создаём архив
        Archiver.createZip(zip, file);

        // список содержимого
        Archiver.listZip(zip);

        // извлекаем в папку restored
        Archiver.extractZip(zip, Paths.get("restored"));

        // удаляем файл из архива
        Archiver.removeFromZip(zip, "todo.txt");

        System.out.println("All operations completed successfully!");
    }
}
