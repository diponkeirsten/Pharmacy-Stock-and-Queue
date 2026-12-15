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

    public static List<ReportRule> defaultRules() {
        List<ReportRule> rules = new ArrayList<>();
        rules.add(new LowStockRule());
        rules.add(new NearExpiryRule());
        rules.add(new ExpiredRule());
        return rules;
}

    public static List<Report> generate(List<Medicine> medicines, ReportRule rule) {
        checkList(medicines);
        if (rule == null) {
            throw new IllegalArgumentException("Report rule is required.");
        }
        List<Report> reports = new ArrayList<>();
        for (Medicine medicine : medicines) {
            if (rule.matches(medicine)) {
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
