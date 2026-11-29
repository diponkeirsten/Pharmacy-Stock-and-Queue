package backend;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Staff {
    private String staffName;
    private String password;

    public Staff(String staffName, String password) {
        if (staffName == null || staffName.isBlank()) {
            throw new IllegalArgumentException("Invalid staff name.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid password.");
        }

        this.staffName = staffName.trim();
        this.password = password;
    }

    public boolean login(String staffName, String password) {
        if (staffName == null || password == null) {
            throw new IllegalArgumentException("Staff name and password are required.");
        }
        return this.staffName.equalsIgnoreCase(staffName.trim()) && this.password.equals(password);
    }

    public List<String> viewReports(Inventory inventory) {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory is required.");
        }
        List<Medicine> medicines = inventory.getMedicineList();
        List<String> alerts = new ArrayList<>();
        for (Report report : Report.displayLowStockMedicines(medicines)) {
            alerts.add("Low stock: " + report.getMedicineName() + " (" + report.getQuantity() + ")");
        }
        for (Report report : Report.displayNearExpirationMedicines(medicines)) {
            alerts.add("Near expiration: " + report.getMedicineName() + " " + report.getExpirationDate());
        }
        for (Report report : Report.displayExpiredMedicines(medicines)) {
            alerts.add("Expired: " + report.getMedicineName() + " " + report.getExpirationDate());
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

    public String getStaffName() {
        return staffName;
    }

    public String getPassword() {
        return password;
    }
}
