package backend;

import java.util.ArrayList;
import java.util.List;

public class Admin {
    private String email;
    private String password;
    private List<Staff> staffList = new ArrayList<>();

    public Admin(String email, String password) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email.");
        }

        String text = email.trim();
        int at = text.indexOf("@");
        int dot = text.lastIndexOf(".");
        if (text.contains(" ") || at < 1 || at != text.lastIndexOf("@")
                || dot < at + 2 || dot == text.length() - 1) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid password.");
        }

        this.email = text;
        this.password = password;
    }

    public boolean login(String email, String password) {
        if (email == null || password == null) {
            throw new IllegalArgumentException("Email and password are required.");
        }
        return this.email.equalsIgnoreCase(email.trim()) && this.password.equals(password);
    }

    public void registerStaff(String staffName, String password) {
        Staff staff = new Staff(staffName, password);
        if (findStaff(staff.getStaffName()) != null) {
            throw new IllegalArgumentException("Staff name is already registered.");
        }
        staffList.add(staff);
    }

    public List<Staff> viewStaff() {
        return new ArrayList<>(staffList);
    }

    public void removeStaff(String staffName) {
        if (staffName == null || staffName.isBlank()) {
            throw new IllegalArgumentException("Invalid staff name.");
        }
        Staff staff = findStaff(staffName.trim());
        if (staff == null) {
            throw new IllegalArgumentException("Staff not found.");
        }
        staffList.remove(staff);
    }

    private Staff findStaff(String staffName) {
        for (Staff staff : staffList) {
            if (staff.getStaffName().equalsIgnoreCase(staffName)) {
                return staff;
            }
        }
        return null;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
