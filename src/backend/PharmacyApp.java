package backend;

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
    private final FileStorage medicineFile;
    private Staff currentStaff = null;
    private boolean adminLoggedIn = false;

    public PharmacyApp() {
        this(null);
    }

    public PharmacyApp(FileStorage medicineFile) {
        this.medicineFile = medicineFile;
        loadMedicines();
    }

    private void saveMedicines() {
        if (medicineFile == null) {
            return;
        }
        List<String> lines = new ArrayList<>();
        for (Medicine m : inventory.getMedicineList()) {
            lines.add(m.getMedicineName() + "," + m.getBrand() + "," + m.getDosage()
                    + "," + m.getQuantity() + "," + m.getExpirationDate());
        }
        medicineFile.createFile();
        medicineFile.saveData(lines);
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
            String[] part = line.split(",");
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
            if (expiry.isBefore(LocalDate.now())) {
                continue;
            }
            inventory.addMedicine(name, brand, dosage, qty, expiry);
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
    }

    public List<String> viewStaffLines() {
        requireAdmin();
        List<String> lines = new ArrayList<>();
        for (Staff staff : admin.viewStaff()) {
            lines.add(staff.getName() + " (" + staff.getRole() + ")");
        }
        return lines;
    }

    public void removeStaff(String name) {
        requireAdmin();
        admin.removeStaff(name);
    }

// Customer operations
    public List<String> availableMedicineLines() {
        List<String> lines = new ArrayList<>();
        for (Medicine medicine : inventory.getAvailableMedicines()) {
            lines.add(medicineLine(medicine));
        }
        return lines;
    }

    public List<String> openSlotLines() {
        List<String> lines = new ArrayList<>();
        for (LocalDateTime slot : scheduler.displayCalendar()) {
            lines.add(slot.toString().replace("T", " "));
        }
        return lines;
    }

    public String bookAppointment(String name, String contact, String medicine, String brand, String dosage, 
        int quantity, LocalDate date, LocalTime time) {
        Customer customer = new Customer(name, contact);
        Appointment appointment = customer.createAppointment(medicine, brand, dosage, quantity, date, time, scheduler, inventory);
        return appointment.viewAppointment();
    }

    public List<String> myAppointmentLines(String name, String contact) {
        Customer customer = new Customer(name, contact);
        List<String> lines = new ArrayList<>();
        for (Appointment appointment : customer.viewAppointments(scheduler)) {
            lines.add(appointment.viewAppointment());
        }
        return lines;
    }

// Staff operations
    public void addMedicine(String name, String brand, String dosage, int quantity, LocalDate expirationDate) {
        Staff staff = requireStaff();
        staff.manageInventory(inventory, name, brand, dosage, quantity, expirationDate);
        saveMedicines();
    }

    public void openSlot(LocalDate date, LocalTime time) {
        requireStaff();
        scheduler.openSlot(date, time);
    }

    public void updateAppointmentStatus(int number, String newStatus) {
        Staff staff = requireStaff();
        Appointment appointment = scheduler.getAppointment(number);
        staff.updateAppointmentsStatus(appointment, newStatus, inventory);
        saveMedicines();
    }

    public int registerWalkIn(String type, String name, String contact, String medicine, String brand, String dosage, int quantity) {
        requireStaff();
        Customer customer = CustomerFactory.create(type, name, contact);
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        if (quantity > inventory.getAvailableQuantity(medicine, brand, dosage, LocalDate.now())) {
            throw new IllegalArgumentException("Insufficient medicine stock");
        }
        
        WalkInQueue entry = WalkInQueue.registerWalkIn(walkInQueue, customer, medicine, brand, dosage, quantity);
        return entry.getQueueNumber();
    }

    public String serveNext() {
        Staff staff = requireStaff();
        List<WalkInQueue> waiting = staff.manageWalkInQueue(walkInQueue);
        if (waiting.isEmpty()) {
            throw new IllegalArgumentException("No customers in line.");
        }
        WalkInQueue next = waiting.get(0);
        next.updateQueueStatus("Completed", inventory);
        saveMedicines();
        return "Served #" + next.getQueueNumber() + " " + next.getCustomerName()
                + " (" + next.getCustomerType() + ")";
    }

    public List<String> viewMedicineLines() {
        requireStaff();
        List<String> lines = new ArrayList<>();
        for (Medicine medicine : inventory.getMedicineList()) {
            lines.add(medicineLine(medicine));
        }
        return lines;
    }

    public List<String> viewAppointmentLines() {
        Staff staff = requireStaff();
        List<String> lines = new ArrayList<>();
        for (Appointment appointment : staff.viewAppointments(scheduler)) {
            lines.add(appointment.viewAppointment());
        }
        return lines;
    }

    public List<String> viewQueueLines() {
        Staff staff = requireStaff();
        List<String> lines = new ArrayList<>();
        for (WalkInQueue entry : staff.manageWalkInQueue(walkInQueue)) {
            lines.add(queueLine(entry));
        }
        for (WalkInQueue entry : walkInQueue) {
            if (!"Waiting".equalsIgnoreCase(entry.getQueueStatus())) {
                lines.add(queueLine(entry));
            }
        }
        return lines;
    }

    public List<String> viewReportLines() {
        Staff staff = requireStaff();
        return staff.viewReports(inventory);
    }

    private String medicineLine(Medicine medicine) {
        return medicine.getMedicineID() + " | " + medicine.getMedicineName() + " " + medicine.getBrand() + " "
                + medicine.getDosage() + " | qty " + medicine.getQuantity() + " | exp " + medicine.getExpirationDate();
    }

    private String queueLine(WalkInQueue entry) {
        return "#" + entry.getQueueNumber() + " " + entry.getCustomerName()
                + " (" + entry.getCustomerType() + ") | "
                + entry.getMedicineName() + " " + entry.getBrand() + " " + entry.getDosage()
                + " x" + entry.getQuantity() + " | " + entry.getQueueStatus();
    }
}
