package backend;

public class Admin {
    private String email;
    private String password;

    public Admin(String email, String password) {

        if (email == null || email.isBlank()) {
        throw new IllegalArgumentException("Invalid email.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid password.");
        }

        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

}