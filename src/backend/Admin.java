package backend;

import java.util.ArrayList;
import java.util.List;

public class Admin extends Staff {
    private List<Staff> staffList = new ArrayList<>();

    public Admin(String email, String password) {
        super(email, password);
        checkEmail(getName());
    }

    private void checkEmail(String email) {
        int at = email.indexOf("@");
        int dot = email.lastIndexOf(".");
        
        if (email.contains(" ") || at < 1 || at != email.lastIndexOf("@") 
            || dot < at + 2 || dot == email.length() - 1) {
            throw new IllegalArgumentException("Invalid email format.");
        }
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
        return getName();
    }

    @Override
    public boolean canManageStaff() {
        return true;
    }

    @Override
    public boolean canManageOperations() {
        return false;
    }

    @Override
    public String getRole() {
        return "Admin";
    }
}
