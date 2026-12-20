package backend;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private final List<Medicine> medicineList;
    private int nextMedicineID;

    public Inventory() {
        this.medicineList = new ArrayList<>();
        this.nextMedicineID = 1;
    }

    public void addMedicine(String medicineName, String brand, String dosage,
            int quantity, LocalDate expirationDate) {
        if (medicineName == null || medicineName.isBlank()
                || brand == null || brand.isBlank()
                || dosage == null || dosage.isBlank()) {
            throw new IllegalArgumentException("Medicine name, brand, and dosage are required.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity.");
        }
        if (expirationDate == null || expirationDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot add expired medicine.");
        }
        if (medicineName.contains(",") || brand.contains(",") || dosage.contains(",")) {
            throw new IllegalArgumentException("Commas are not allowed in medicine details.");
        }

        for (Medicine m : medicineList) {
            if (isSameMedicine(m, medicineName, brand, dosage) && m.getExpirationDate().equals(expirationDate)) {
                increase(m, quantity);
                return;
            }
        }

        String id = "MED-" + nextMedicineID++;
        medicineList.add(new Medicine(id, medicineName, brand, dosage, quantity, expirationDate));
    }

    void addSavedMedicine(String medicineName, String brand, String dosage,
            int quantity, LocalDate expirationDate) {
        String id = "MED-" + nextMedicineID++;
        medicineList.add(new Medicine(id, medicineName, brand, dosage, quantity, expirationDate));
    }

    public void addQuantity(String medicineName, String brand, String dosage, int additionalQuantity,
            LocalDate expirationDate) {
        if (additionalQuantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity.");
        }
        Medicine wanted = new Medicine("check", medicineName, brand, dosage, additionalQuantity, expirationDate);
        requireNotExpired(expirationDate);
        Medicine medicine = findMatch(wanted);
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine not found in inventory.");
        }
        increase(medicine, additionalQuantity);
    }

    public void editMedicine(String medicineID, String medicineName, String brand,
            String dosage, int quantity, LocalDate expirationDate) {
        if ((medicineName != null && medicineName.contains(","))
                || (brand != null && brand.contains(","))
                || (dosage != null && dosage.contains(","))) {
            throw new IllegalArgumentException("Commas are not allowed in medicine details.");
        }
        Medicine old = findByID(medicineID);
        Medicine edited = new Medicine(old.getMedicineID(), medicineName, brand, dosage, quantity, expirationDate);
        if (!expirationDate.equals(old.getExpirationDate())) {
            requireNotExpired(expirationDate);
        }
        Medicine match = findMatch(edited);
        if (match != null && match != old) {
            throw new IllegalArgumentException("The record already exist");
        }
        medicineList.set(medicineList.indexOf(old), edited);
    }

    public void deleteMedicine(String medicineID) {
        medicineList.remove(findByID(medicineID));
    }

    public List<Medicine> getAvailableMedicines() {
        List<Medicine> available = new ArrayList<>();
        for (Medicine medicine : getMedicineList()) {
            if (!medicine.getExpirationDate().isBefore(LocalDate.now()) && medicine.getQuantity() > 0) {
                available.add(medicine);
            }
        }
        return available;
    }

    public List<Medicine> getMedicineList() {
        List<Medicine> copies = new ArrayList<>();
        for (Medicine m : medicineList) {
            copies.add(new Medicine(m.getMedicineID(), m.getMedicineName(), m.getBrand(),
                    m.getDosage(), m.getQuantity(), m.getExpirationDate()));
        }
        return copies;
    }

    long getAvailableQuantity(String medicineName, String brand, String dosage, LocalDate date) {
        long total = 0;
        for (Medicine medicine : medicineList) {
            if (isSameMedicine(medicine, medicineName, brand, dosage)
                    && !medicine.getExpirationDate().isBefore(date)) {
                total += medicine.getQuantity();
            }
        }
        return total;
    }

    void deductStock(String medicineName, String brand, String dosage, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity.");
        }
        LocalDate today = LocalDate.now();
        if (quantity > getAvailableQuantity(medicineName, brand, dosage, today)) {
            throw new IllegalArgumentException("Not enough stock to complete this transaction.");
        }

        int remaining = quantity;
        while (remaining > 0) {
            Medicine earliest = null;
            for (Medicine medicine : medicineList) {
                if (isSameMedicine(medicine, medicineName, brand, dosage)
                        && !medicine.getExpirationDate().isBefore(today)
                        && medicine.getQuantity() > 0
                        && (earliest == null
                                || medicine.getExpirationDate().isBefore(earliest.getExpirationDate()))) {
                    earliest = medicine;
                }
            }
            int taken = Math.min(remaining, earliest.getQuantity());
            earliest.updateStock(earliest.getQuantity() - taken);
            remaining -= taken;
        }
    }

    private Medicine findByID(String medicineID) {
        if (medicineID == null || medicineID.isBlank()) {
            throw new IllegalArgumentException("Medicine ID cannot be empty.");
        }
        for (Medicine medicine : medicineList) {
            if (medicine.getMedicineID().equals(medicineID.trim())) {
                return medicine;
            }
        }
        throw new IllegalArgumentException("Medicine not found in inventory.");
    }

    private Medicine findMatch(Medicine wanted) {
        for (Medicine medicine : medicineList) {
            if (isSameMedicine(medicine, wanted.getMedicineName(), wanted.getBrand(), wanted.getDosage())
                    && medicine.getExpirationDate().equals(wanted.getExpirationDate())) {
                return medicine;
            }
        }
        return null;
    }

    private boolean isSameMedicine(Medicine medicine, String medicineName, String brand, String dosage) {
        return medicine.getMedicineName().equalsIgnoreCase(medicineName)
                && medicine.getBrand().equalsIgnoreCase(brand)
                && medicine.getDosage().equalsIgnoreCase(dosage);
    }

    private void increase(Medicine medicine, int additionalQuantity) {
        if (additionalQuantity > Integer.MAX_VALUE - medicine.getQuantity()) {
            throw new IllegalArgumentException("Quantity is too large.");
        }
        medicine.updateStock(medicine.getQuantity() + additionalQuantity);
    }

    private void requireNotExpired(LocalDate expirationDate) {
        if (expirationDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Medicine is already expired.");
        }
    }
}
