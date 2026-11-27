package backend;

public class Staff {
    private String staffName;
    private String password;

    public Staff (String staffName, String password) {

        if (staffName == null || staffName.isBlank()) {
            throw new IllegalArgumentException("Invalid staff name.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid password.");
        }
        
        this.staffName = staffName;
        this.password = password;
    }

    public String getStaffName() {
        return staffName;
    }

    public String getPassword() {
        return password;
    }
}
