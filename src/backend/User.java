package backend;

public abstract class User {
    private final String name;

    protected User(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid name.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    public abstract String getRole();
}