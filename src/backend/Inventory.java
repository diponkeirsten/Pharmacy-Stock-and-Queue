package backend;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class Inventory {
    private List<Medicine> medicineList;
    private int nextMedicineID;

    public Inventory() {
        this.medicineList = new ArrayList<>();
        this.nextMedicineID = 1;
    }

    public void addMedicine(String medicineName, String brand, String dosage, int quantity, LocalDate expirationDate) {
        String medicineID = String.format("%05d", nextMedicineID);

        Medicine medicine = new Medicine(
            medicineID, medicineName, brand, dosage, quantity, expirationDate
        );
        
        medicineList.add(medicine);
        nextMedicineID++;
    }


    public void addQuantity(String medicineName, String brand, String dosage,
            int additionalQuantity, LocalDate expirationDate) {

        if (additionalQuantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity.");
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
        if (expirationDate == null) {
            throw new IllegalArgumentException("Invalid expiration date.");
        }

        for (Medicine medicine : medicineList) {
            if (medicine.getMedicineName().equalsIgnoreCase(medicineName)
                    && medicine.getBrand().equalsIgnoreCase(brand)
                    && medicine.getDosage().equalsIgnoreCase(dosage)
                    && medicine.getExpirationDate().equals(expirationDate)) {

                int newQuantity = medicine.getQuantity() + additionalQuantity;
                medicine.setQuantity(newQuantity);
                return;
            }

        }

        throw new IllegalArgumentException("Medicine not found in inventory.");
    }


    public List<Medicine> getMedicineList() {
        return new ArrayList<>(medicineList);
    }
}
