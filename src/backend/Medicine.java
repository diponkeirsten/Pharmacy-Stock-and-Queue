package backend;

import java.time.LocalDate;

public class Medicine {
    private String medicineID;
    private String medicineName;
    private String brand;
    private String dosage;
    private int quantity;
    private LocalDate expirationDate;

    public Medicine(String medicineID, String medicineName, String brand, String dosage,
            int quantity, LocalDate expirationDate) {

        if (medicineID == null || medicineID.isBlank()) {
            throw new IllegalArgumentException("Medicine ID cannot be empty.");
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
        if (quantity < 0) {
            throw new IllegalArgumentException("Invalid quantity.");
        }
        if (expirationDate == null) {
            throw new IllegalArgumentException("Invalid expiration date.");
        }

        this.medicineID = medicineID.trim();
        this.medicineName = medicineName.trim();
        this.brand = brand.trim();
        this.dosage = dosage.trim();
        this.quantity = quantity;
        this.expirationDate = expirationDate;
    }

    public void updateStock(int newQuantity) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be less than zero.");
        }
        this.quantity = newQuantity;
    }

    public String getMedicineID() {
        return medicineID;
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

    public LocalDate getExpirationDate() {
        return expirationDate;
    }
}
