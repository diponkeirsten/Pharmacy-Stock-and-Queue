package backend;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class PharmacyApp {
    private final Inventory inventory = new Inventory();
    private final AppointmentScheduler scheduler = new AppointmentScheduler();
    private final List<WalkInQueue> walkInQueue = new ArrayList<>();
    private final Admin admin = new Admin("admin@pharmacy.com", "admin123");

    private final FileStorage staffFile;
    private final FileStorage slotsFile;
    private final FileStorage appointmentsFile;
    private final FileStorage medicineFile;
    private final FileStorage walkInFile;

    private Staff currentStaff = null;
    private boolean adminLoggedIn = false;

    public PharmacyApp() {
        this.staffFile = null;
        this.slotsFile = null;
        this.appointmentsFile = null;
        this.medicineFile = null;
        this.walkInFile = null;
    }

    public PharmacyApp(FileStorage medicineFile) {
        this.staffFile = null;
        this.slotsFile = null;
        this.appointmentsFile = null;
        this.medicineFile = medicineFile;
        this.walkInFile = null;
        loadMedicines();
    }

    public PharmacyApp(String dataDir) {
        if (dataDir == null || dataDir.isBlank()) {
            throw new IllegalArgumentException("Data directory cannot be empty.");
        }
        File dir = new File(dataDir.trim());
        if (!dir.exists()) {
            dir.mkdirs();
        }
        this.staffFile = new FileStorage(new File(dir, "staff.csv").getPath());
        this.slotsFile = new FileStorage(new File(dir, "slots.csv").getPath());
        this.appointmentsFile = new FileStorage(new File(dir, "appointments.csv").getPath());
        this.medicineFile = new FileStorage(new File(dir, "medicines.csv").getPath());
        this.walkInFile = new FileStorage(new File(dir, "walk_in_queue.csv").getPath());
        loadAllCsv();
    }

    private String cleanCsv(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(",", " ").trim();
    }

    private void writeLines(FileStorage storage, List<String> lines) {
        if (storage == null) {
            return;
        }
        storage.createFile();
        storage.saveData(lines);
    }

    private void loadAllCsv() {
        loadStaff();
        loadMedicines();
        loadSlots();
        loadAppointments();
        loadWalkIns();
    }

    private void saveStaff() {
        if (staffFile == null) {
            return;
        }
        List<String> lines = new ArrayList<>();
        for (Staff staff : admin.viewStaff()) {
            lines.add(cleanCsv(staff.getStaffName()) + "," + cleanCsv(staff.getPassword()));
        }
        writeLines(staffFile, lines);
    }

    private void loadStaff() {
        if (staffFile == null || !staffFile.checkFileExists()) {
            return;
        }
        int lineNumber = 0;
        for (String line : staffFile.loadData()) {
            lineNumber++;
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            String[] part = line.split(",", -1);
            if (part.length != 2) {
                throw new IllegalStateException(
                        "Damaged CSV line " + lineNumber + " in " + staffFile.getFileName() + ": expected 2 columns.");
            }
            admin.registerStaff(part[0].trim(), part[1].trim());
        }
    }

    private void saveSlots() {
        if (slotsFile == null) {
            return;
        }
        List<String> lines = new ArrayList<>();
        for (LocalDateTime slot : scheduler.getAllSlots()) {
            lines.add(slot.toString());
        }
        writeLines(slotsFile, lines);
    }

    private void loadSlots() {
        if (slotsFile == null || !slotsFile.checkFileExists()) {
            return;
        }
        int lineNumber = 0;
        for (String line : slotsFile.loadData()) {
            lineNumber++;
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            try {
                LocalDateTime slot = LocalDateTime.parse(line.trim());
                if (!slot.isBefore(LocalDateTime.now())) {
                    scheduler.openSlot(slot.toLocalDate(), slot.toLocalTime());
                }
            } catch (Exception e) {
                throw new IllegalStateException(
                        "Damaged CSV data on line " + lineNumber + " in " + slotsFile.getFileName() + ".");
            }
        }
    }

    private void saveAppointments() {
        if (appointmentsFile == null) {
            return;
        }
        List<String> lines = new ArrayList<>();
        for (Appointment appt : scheduler.getAppointmentList()) {
            lines.add(cleanCsv(appt.getCustomerName()) + ","
                    + cleanCsv(appt.getContact()) + ","
                    + cleanCsv(appt.getMedicineName()) + ","
                    + cleanCsv(appt.getBrand()) + ","
                    + cleanCsv(appt.getDosage()) + ","
                    + appt.getQuantity() + ","
                    + appt.getPickupDate() + ","
                    + appt.getPickupTime() + ","
                    + cleanCsv(appt.getStatus()));
        }
        writeLines(appointmentsFile, lines);
    }

    private void loadAppointments() {
        if (appointmentsFile == null || !appointmentsFile.checkFileExists()) {
            return;
        }
        int lineNumber = 0;
        for (String line : appointmentsFile.loadData()) {
            lineNumber++;
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            String[] part = line.split(",", -1);
            if (part.length != 9) {
                throw new IllegalStateException(
                        "Damaged CSV line " + lineNumber + " in " + appointmentsFile.getFileName()
                                + ": expected 9 columns.");
            }
            try {
                int qty = Integer.parseInt(part[5].trim());
                LocalDate date = LocalDate.parse(part[6].trim());
                LocalTime time = LocalTime.parse(part[7].trim());
                Appointment appt = new Appointment(
                        part[0].trim(), part[1].trim(), part[2].trim(),
                        part[3].trim(), part[4].trim(), qty, date, time, part[8].trim());
                scheduler.addSavedAppointment(appt);
            } catch (Exception e) {
                throw new IllegalStateException(
                        "Damaged CSV data on line " + lineNumber + " in " + appointmentsFile.getFileName() + ".");
            }
        }
    }

    private void saveMedicines() {
        if (medicineFile == null) {
            return;
        }
        List<String> lines = new ArrayList<>();
        for (Medicine m : inventory.getMedicineList()) {
            lines.add(cleanCsv(m.getMedicineName()) + ","
                    + cleanCsv(m.getBrand()) + ","
                    + cleanCsv(m.getDosage()) + ","
                    + m.getQuantity() + ","
                    + m.getExpirationDate());
        }
        writeLines(medicineFile, lines);
    }

    private void loadMedicines() {
        if (medicineFile == null || !medicineFile.checkFileExists()) {
            return;
        }
        int lineNumber = 0;
        for (String line : medicineFile.loadData()) {
            lineNumber++;
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            String[] part = line.split(",", -1);
            if (part.length != 5) {
                throw new IllegalStateException(
                        "Damaged CSV line " + lineNumber + " in " + medicineFile.getFileName() + ": expected 5 columns.");
            }
            String name = part[0].trim();
            String brand = part[1].trim();
            String dosage = part[2].trim();
            int qty;
            LocalDate expiry;
            try {
                qty = Integer.parseInt(part[3].trim());
                expiry = LocalDate.parse(part[4].trim());
            } catch (Exception e) {
                throw new IllegalStateException(
                        "Damaged CSV data on line " + lineNumber + " in " + medicineFile.getFileName() + ".");
            }
            try {
                inventory.addSavedMedicine(name, brand, dosage, qty, expiry);
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException(
                        "Damaged CSV data on line " + lineNumber + " in " + medicineFile.getFileName() + ".");
            }
        }
    }

    private void saveWalkIns() {
        if (walkInFile == null) {
            return;
        }
        List<String> lines = new ArrayList<>();
        for (WalkInQueue entry : walkInQueue) {
            lines.add(entry.getQueueNumber() + ","
                    + cleanCsv(entry.getCustomerType()) + ","
                    + cleanCsv(entry.getCustomerName()) + ","
                    + cleanCsv(entry.getContact()) + ","
                    + cleanCsv(entry.getMedicineName()) + ","
                    + cleanCsv(entry.getBrand()) + ","
                    + cleanCsv(entry.getDosage()) + ","
                    + entry.getQuantity() + ","
                    + cleanCsv(entry.getQueueStatus()));
        }
        writeLines(walkInFile, lines);
    }

    private void loadWalkIns() {
        if (walkInFile == null || !walkInFile.checkFileExists()) {
            return;
        }
        int lineNumber = 0;
        for (String line : walkInFile.loadData()) {
            lineNumber++;
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            String[] part = line.split(",", -1);
            if (part.length != 9) {
                throw new IllegalStateException(
                        "Damaged CSV line " + lineNumber + " in " + walkInFile.getFileName()
                                + ": expected 9 columns.");
            }
            try {
                int queueNo = Integer.parseInt(part[0].trim());
                Customer customer = CustomerFactory.create(part[1].trim(), part[2].trim(), part[3].trim());
                int qty = Integer.parseInt(part[7].trim());
                WalkInQueue entry = new WalkInQueue(
                        queueNo, customer, part[4].trim(), part[5].trim(),
                        part[6].trim(), qty, part[8].trim());
                walkInQueue.add(entry);
            } catch (Exception e) {
                throw new IllegalStateException(
                        "Damaged CSV data on line " + lineNumber + " in " + walkInFile.getFileName() + ".");
            }
        }
    }

    // Login and logout for Admin and Staff
    public void loginAdmin(String email, String password) {
        if (!admin.login(email, password)) {
            throw new IllegalArgumentException("Incorrect email or password.");
        }
        logout();
        adminLoggedIn = true;
    }

    public void loginStaff(String name, String password) {
        for (Staff staff : admin.viewStaff()) {
            if (staff.login(name, password)) {
                logout();
                currentStaff = staff;
                return;
            }
        }
        throw new IllegalArgumentException("Incorrect staff name or password.");
    }

    public void logout() {
        currentStaff = null;
        adminLoggedIn = false;
    }

    private Staff requireStaff() {
        if (currentStaff == null) {
            throw new IllegalStateException("Log in your staff account.");
        }
        if (!currentStaff.canManageOperations()) {
            throw new IllegalStateException("This account cannot manage operations.");
        }
        return currentStaff;
    }

    private void requireAdmin() {
        if (!adminLoggedIn || !admin.canManageStaff()) {
            throw new IllegalStateException("Log in your admin account.");
        }
    }

    // Admin operations
    public void registerStaff(String name, String password) {
        requireAdmin();
        admin.registerStaff(name, password);
        saveStaff();
    }

    public List<String> viewStaff() {
        requireAdmin();
        List<String> names = new ArrayList<>();
        for (Staff staff : admin.viewStaff()) {
            names.add(staff.getStaffName());
        }
        return names;
    }

    public void removeStaff(String name) {
        requireAdmin();
        admin.removeStaff(name);
        saveStaff();
    }

    // Customer operations
    public List<Medicine> listAvailableMedicines() {
        return inventory.getAvailableMedicines();
    }

    public List<LocalDateTime> listOpenSlots() {
        return scheduler.displayCalendar();
    }

    public List<LocalDateTime> listAllSlots() {
        return scheduler.getAllSlots();
    }

    public String bookAppointment(String name, String contact, String medicine, String brand, String dosage,
            int quantity, LocalDate date, LocalTime time) {
        Customer customer = new Customer(name, contact);
        Appointment appointment = customer.createAppointment(
                medicine, brand, dosage, quantity, date, time, scheduler, inventory);
        saveAppointments();
        saveSlots();
        return appointment.viewAppointment();
    }

    public List<Appointment> listMyAppointments(String name, String contact) {
        Customer customer = new Customer(name, contact);
        return customer.viewAppointments(scheduler);
    }

    // Staff operations
    public void addMedicine(String name, String brand, String dosage, int quantity, LocalDate expirationDate) {
        Staff staff = requireStaff();
        staff.manageInventory(inventory, name, brand, dosage, quantity, expirationDate);
        saveMedicines();
    }

    public void editMedicine(String id, String name, String brand, String dosage, int quantity, LocalDate expirationDate) {
        requireStaff();
        inventory.editMedicine(id, name, brand, dosage, quantity, expirationDate);
        saveMedicines();
    }

    public void deleteMedicine(String id) {
        requireStaff();
        inventory.deleteMedicine(id);
        saveMedicines();
    }

    public void openSlot(LocalDate date, LocalTime time) {
        requireStaff();
        scheduler.openSlot(date, time);
        saveSlots();
    }

    public void updateAppointmentStatus(int number, String newStatus) {
        Staff staff = requireStaff();
        Appointment appointment = scheduler.getAppointment(number);
        staff.updateAppointmentsStatus(appointment, newStatus, inventory);
        saveAppointments();
        saveMedicines();
    }

    public int registerWalkIn(String type, String name, String contact, String medicine,
            String brand, String dosage, int quantity) {
        requireStaff();
        Customer customer = CustomerFactory.create(type, name, contact);

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        if (quantity > inventory.getAvailableQuantity(medicine, brand, dosage, LocalDate.now())) {
            throw new IllegalArgumentException("Insufficient medicine stock");
        }

        WalkInQueue entry = WalkInQueue.registerWalkIn(walkInQueue, customer, medicine, brand, dosage, quantity);
        saveWalkIns();
        return entry.getQueueNumber();
    }

    public void updateWalkInStatus(int queueNumber, String newStatus) {
        requireStaff();
        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("Invalid queue status.");
        }
        WalkInQueue target = null;
        for (WalkInQueue entry : walkInQueue) {
            if (entry.getQueueNumber() == queueNumber) {
                target = entry;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Walk-in entry not found.");
        }
        String trimmed = newStatus.trim();
        target.updateQueueStatus(trimmed, inventory);
        if ("Completed".equalsIgnoreCase(trimmed)) {
            saveMedicines();
        }
        saveWalkIns();
    }

    public List<Medicine> listMedicines() {
        requireStaff();
        return inventory.getMedicineList();
    }

    public List<Appointment> listAppointments() {
        Staff staff = requireStaff();
        return staff.viewAppointments(scheduler);
    }

    public List<WalkInQueue> listWalkIns() {
        Staff staff = requireStaff();
        List<WalkInQueue> ordered = new ArrayList<>(staff.manageWalkInQueue(walkInQueue));
        for (WalkInQueue entry : walkInQueue) {
            if (!"Waiting".equalsIgnoreCase(entry.getQueueStatus())) {
                ordered.add(entry);
            }
        }
        return ordered;
    }

    public List<String> viewReports() {
        Staff staff = requireStaff();
        return staff.viewReports(inventory);
    }
}
