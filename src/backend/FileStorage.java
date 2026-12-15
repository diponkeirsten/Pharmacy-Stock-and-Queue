package backend;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileStorage {
    private String fileName;

    public FileStorage(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name cannot be empty.");
        }
        this.fileName = fileName.trim();
    }

    public boolean checkFileExists() {
        File file = new File(fileName);
        return file.isFile();
    }

    public void createFile() {
        if (checkFileExists()) {
            return;
        }
        
        try {
            File file = new File(fileName);
            if (!file.createNewFile()) {
                throw new IllegalStateException("Could not create " + fileName);
            }
        } 
        catch (IOException e) {
            throw new IllegalStateException("Could not create " + fileName);
        }
    }

    public List<String> loadData() {
        requireFile();
        List<String> lines = new ArrayList<>();
        
        try (Scanner reader = new Scanner(new File(fileName), "UTF-8")) {
            while (reader.hasNextLine()) {
                lines.add(reader.nextLine());
            }

            if (reader.ioException() != null) {
                throw new IllegalStateException("Could not read " + fileName);
            }
        } 
        catch (IOException e) {
            throw new IllegalStateException("Could not read " + fileName);
        }
        return lines;
    }

    public void saveData(List<String> lines) {
        if (lines == null) {
            throw new IllegalArgumentException("Data is required.");
        }
        for (String line : lines) {
            checkLine(line);
        }
        try (PrintWriter writer = new PrintWriter(fileName, "UTF-8")) {
            for (String line : lines) {
                writer.println(line);
            }

            if (writer.checkError()) {
                throw new IllegalStateException("Could not save " + fileName);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not save " + fileName);
        }
    }

    public void updateData(int index, String line) {
        checkLine(line);
        List<String> lines = loadData();
        checkIndex(index, lines);
        lines.set(index, line);
        saveData(lines);
    }

    public void deleteData(int index) {
        List<String> lines = loadData();
        checkIndex(index, lines);
        lines.remove(index);
        saveData(lines);
    }

    public String getFileName() {
        return fileName;
    }

    private void requireFile() {
        if (!checkFileExists()) {
            throw new IllegalStateException("File does not exist: " + fileName);
        }
    }

    private void checkLine(String line) {
        if (line == null || line.isBlank() || line.contains("\n") || line.contains("\r")) {
            throw new IllegalArgumentException("Each record must be one non-empty line.");
        }
    }

    private void checkIndex(int index, List<String> lines) {
        if (index < 0 || index >= lines.size()) {
            throw new IllegalArgumentException("Record not found.");
        }
    }
}
