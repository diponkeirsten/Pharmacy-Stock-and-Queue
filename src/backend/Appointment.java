package backend;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private final String customerName;
    private final String contact;
    private final String medicineName;
    private final String brand;
    private final String dosage;
    private final int quantity;
    private final LocalDate pickupDate;
    private final LocalTime pickupTime;
    private String status;

    public Appointment(String customerName, String contact, String medicineName, String brand,
            String dosage, int quantity, LocalDate pickupDate, LocalTime pickupTime, String status) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Invalid customer name.");
        }

        Customer.checkContact(contact);

        if (medicineName == null || medicineName.isBlank()) {
            throw new IllegalArgumentException("Enter a valid medicine name.");
        }
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Enter a valid brand.");
        }
        if (dosage == null || dosage.isBlank()) {
            throw new IllegalArgumentException("Enter a valid dosage.");
        }
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Invalid status.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity.");
        }
        if (pickupDate == null) {
            throw new IllegalArgumentException("Enter a valid pickup date.");
        }
        if (pickupTime == null) {
            throw new IllegalArgumentException("Enter a valid pickup time.");
        }
        if (!status.trim().equalsIgnoreCase("Pending")
                && !status.trim().equalsIgnoreCase("Approved")
                && !status.trim().equalsIgnoreCase("Ready to Pick-up")
                && !status.trim().equalsIgnoreCase("Completed")) {
            throw new IllegalArgumentException("Status must be Pending, Approved, Ready to Pick-up, or Completed.");
        }

        this.customerName = customerName.trim();
        this.contact = contact.trim();
        this.medicineName = medicineName.trim();
        this.brand = brand.trim();
        this.dosage = dosage.trim();
        this.quantity = quantity;
        this.pickupDate = pickupDate;
        this.pickupTime = pickupTime;
        this.status = status.trim();
    }

    public static Appointment createAppointment(String customerName, String contact, String medicineName,
            String brand, String dosage, int quantity, LocalDate pickupDate, LocalTime pickupTime) {
        return new Appointment(customerName, contact, medicineName, brand, dosage,
                quantity, pickupDate, pickupTime, "Pending");
    }

    public String viewAppointment() {
        return customerName + " | " + medicineName + " " + brand + " " + dosage + " | Qty: " + quantity
                + " | " + pickupDate + " " + pickupTime + " | " + status;
    }

    public String getNextStatus() {
        if (status.equalsIgnoreCase("Pending")) {
            return "Approved";
        }
        if (status.equalsIgnoreCase("Approved")) {
            return "Ready to Pick-up";
        }
        if (status.equalsIgnoreCase("Ready to Pick-up")) {
            return "Completed";
        }
        return null;
    }

    public void updateStatus(String newStatus, Inventory inventory) {
        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("Invalid status.");
        }
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory is required.");
        }
        String next = getNextStatus();
        if (next == null) {
            throw new IllegalArgumentException("Appointment is already completed.");
        }
        if (!newStatus.trim().equalsIgnoreCase(next)) {
            throw new IllegalArgumentException("The next status must be " + next + ".");
        }
        if (next.equals("Completed")) {
            inventory.deductStock(medicineName, brand, dosage, quantity);
        }
        status = next;
    }

    public String getCustomerName() { 
        return customerName; 
    }
    public String getContact() {
        return contact; 
    }
    public String getMedicineName() {
        return medicineName; 
    }
    public String getBrand() { 
        return brand; 
    }
    public String getDosage() { 
        return dosage; 
    }
    public int getQuantity() {
        return quantity; 
    }
    public LocalDate getPickupDate() {
        return pickupDate; 
    }
    public LocalTime getPickupTime() {
        return pickupTime; 
    }
    public String getStatus() { 
        return status; 
    }
}
