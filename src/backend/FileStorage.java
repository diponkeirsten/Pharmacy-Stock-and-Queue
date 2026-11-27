package backend;

public class FileStorage {
    private String fileName;

    public FileStorage (String fileName) {

        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name cannot be empty.");
        }
        
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }
}
