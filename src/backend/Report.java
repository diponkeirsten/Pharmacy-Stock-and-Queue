package backend;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Report {
    private String medicineID;
    private String medicineName;
    private String brand;
    private String dosage;
    private int quantity;
    private LocalDate expirationDate;

    public Report (String medicineID, String medicineName, String brand, String dosage,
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

        this.medicineID = medicineID;
        this.medicineName = medicineName;
        this.brand = brand;
        this.dosage = dosage;
        this.quantity = quantity;
        this.expirationDate = expirationDate;
    }

    public static List<Report> displayLowStockMedicines(List<Medicine> medicines) {
        checkList(medicines);
        List<Report> reports = new ArrayList<>();
        for (Medicine medicine : medicines) {
            if (medicine.getQuantity() < 51) {
                reports.add(from(medicine));
            }
        }
        return reports;
    }


    public static List<Report> displayNearExpirationMedicines(List<Medicine> medicines) {
        checkList(medicines);
        LocalDate today = LocalDate.now();
        List<Report> reports = new ArrayList<>();
        for (Medicine medicine : medicines) {
            LocalDate date = medicine.getExpirationDate();
            if (!date.isBefore(today) && !date.isAfter(today.plusMonths(1))) {
                reports.add(from(medicine));
            }
        }
        return reports;
    }

    public static List<Report> displayExpiredMedicines(List<Medicine> medicines) {
        checkList(medicines);
        List<Report> reports = new ArrayList<>();
        for (Medicine medicine : medicines) {
            if (medicine.getExpirationDate().isBefore(LocalDate.now())) {
                reports.add(from(medicine));
            }
        }
        return reports;
    }

    private static void checkList(List<Medicine> medicines) {
        if (medicines == null) {
            throw new IllegalArgumentException("Medicine list is required.");
        }
    }

    private static Report from(Medicine m) {
        return new Report(m.getMedicineID(), m.getMedicineName(), m.getBrand(),
                m.getDosage(), m.getQuantity(), m.getExpirationDate());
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