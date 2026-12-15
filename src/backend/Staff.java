package backend;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Staff extends User {
    private final String password;

    public Staff(String staffName, String password) {
        super(staffName);
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid password.");
        }
        this.password = password;
    }

    public boolean login(String staffName, String password) {
        if (staffName == null || password == null) {
            throw new IllegalArgumentException("Staff name and password are required.");
        }
        return getName().equalsIgnoreCase(staffName.trim()) && this.password.equals(password);
    }

    public List<String> viewReports(Inventory inventory) {
        return viewReports(inventory, Report.defaultRules());
    }

    public List<String> viewReports(Inventory inventory, List<ReportRule> rules) {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory is required.");
        }
        if (rules == null) {
            throw new IllegalArgumentException("Report rules are required.");
        }
        List<Medicine> medicines = inventory.getMedicineList();
        List<String> alerts = new ArrayList<>();
        for (ReportRule rule : rules) {
            for (Report report : Report.generate(medicines, rule)) {
                alerts.add(rule.getName() + ": " + report.getMedicineName()
                        + " (qty " + report.getQuantity() + ", exp " + report.getExpirationDate() + ")");
            }
        }
        return alerts;
    }

    public void manageInventory(Inventory inventory, String medicineName, String brand,
            String dosage, int quantity, LocalDate expirationDate) {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory is required.");
        }
        inventory.addMedicine(medicineName, brand, dosage, quantity, expirationDate);
    }

    public List<Appointment> viewAppointments(AppointmentScheduler scheduler) {
        if (scheduler == null) {
            throw new IllegalArgumentException("Scheduler is required.");
        }
        return scheduler.getAppointmentList();
    }

    public void updateAppointmentsStatus(Appointment appointment, String newStatus, Inventory inventory) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment is required.");
        }
        appointment.updateStatus(newStatus, inventory);
    }

    public List<WalkInQueue> manageWalkInQueue(List<WalkInQueue> queue) {
        return WalkInQueue.arrangeQueue(queue);
    }

    public boolean canManageStaff() {
        return false;
    }

    public boolean canManageOperations() {
        return true;
    }

    @Override
    public String getRole() {
        return "Staff";
    }

    public String getStaffName() {
        return getName();
    }

    public String getPassword() {
        return password;
    }
}
