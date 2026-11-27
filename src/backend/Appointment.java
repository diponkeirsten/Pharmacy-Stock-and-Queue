package backend;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private String customerName;
    private String contact;
    private String medicineName;
    private String brand;
    private String dosage;  
    private int quantity;
    private LocalDate pickupDate;
    private LocalTime pickupTime;
    private String status;

    public Appointment(String customerName, String contact, String medicineName, String brand, 
        String dosage, int quantity, LocalDate pickupDate, LocalTime pickupTime, String status) {

        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Invalid customer name.");
        }
        if (contact == null || contact.isBlank()) {
            throw new IllegalArgumentException("Invalid contact information.");
        }
        if (medicineName == null || medicineName.isBlank()) {
            throw new IllegalArgumentException("Medicine cannot be empty.");
        }
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Brand cannot be empty.");
        }
        if (dosage == null || dosage.isBlank()) {
            throw new IllegalArgumentException("Dosage cannot be empty.");
        }
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Invalid status.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity.");
        }
        if (pickupDate == null) {
            throw new IllegalArgumentException("Invalid pickup date.");
        }
        if (pickupTime == null) {
            throw new IllegalArgumentException("Invalid pickup time.");
        }

        this.customerName = customerName;
        this.contact = contact;
        this.medicineName = medicineName;
        this.brand = brand;
        this.dosage = dosage;
        this.quantity = quantity;
        this.pickupDate = pickupDate;
        this.pickupTime = pickupTime;
        this.status = status;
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