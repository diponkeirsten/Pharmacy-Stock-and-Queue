package tests;

import backend.*;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;

public class MainFlowTest {
    static int passed = 0;
    static int failed = 0;

    static void check(String what, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + what);
        } else {
            failed++;
            System.out.println("FAIL  " + what);
        }
    }

    public static void main(String[] args) {
        File file = new File("medicines.txt");
        file.delete();
        PharmacyApp app = new PharmacyApp(new FileStorage("medicines.txt"));
        LocalDate day = LocalDate.now().plusDays(2);

        app.loginAdmin("admin@pharmacy.com", "admin123");
        app.registerStaff("Maria", "secret1");
        check("admin sees 1 staff", app.viewStaff().size() == 1);
        app.logout();

        app.loginStaff("Maria", "secret1");
        app.addMedicine("Paracetamol", "Biogesic", "500mg", 200, LocalDate.now().plusMonths(8));
        app.addMedicine("Amoxicillin", "Amoxil", "250mg", 30, LocalDate.now().plusMonths(6));
        app.addMedicine("Cetirizine", "Allerkid", "10mg", 100, LocalDate.now().plusDays(10));
        app.openSlot(day, LocalTime.of(9, 0));
        check("3 medicines in the list", app.listAvailableMedicines().size() == 3);
        check("1 open slot", app.listOpenSlots().size() == 1);

        String booked = app.bookAppointment("Ana Cruz", "09171234567", "Paracetamol", "Biogesic", "500mg", 10, day, LocalTime.of(9, 0));
        check("booking is Pending", booked.endsWith("Pending"));
        check("customer sees own booking", app.listMyAppointments("Ana Cruz", "09171234567").size() == 1);
        check("staff sees appointments", app.listAppointments().size() == 1);

        app.updateAppointmentStatus(1, "Approved");
        app.updateAppointmentStatus(1, "Ready to Pick-up");
        app.updateAppointmentStatus(1, "Completed");
        check("stock deducted to 190", app.listMedicines().get(0).getQuantity() == 190);

        int regular = app.registerWalkIn("Regular", "Ben", "09181234567", "Paracetamol", "Biogesic", "500mg", 2);
        int senior = app.registerWalkIn("Senior", "Flor", "09191234567", "Paracetamol", "Biogesic", "500mg", 1);
        check("senior served first", app.listWalkIns().get(0).getQueueNumber() == senior);
        app.updateWalkInStatus(senior, "Completed");
        check("then regular", app.listWalkIns().get(0).getQueueNumber() == regular);
        app.updateWalkInStatus(regular, "Completed");
        check("stock now 187", app.listMedicines().get(0).getQuantity() == 187);

        check("report: low stock Amoxicillin", app.viewReports().stream()
                .anyMatch(r -> r.startsWith("Low stock") && r.contains("Amoxicillin")));
        check("report: near expiry Cetirizine", app.viewReports().stream()
                .anyMatch(r -> r.startsWith("Near expiration") && r.contains("Cetirizine")));

        PharmacyApp again = new PharmacyApp(new FileStorage("medicines.txt"));
        check("stock survived restart", again.listAvailableMedicines().get(0).getQuantity() == 187);

        file.delete();
        System.out.println("\nPassed: " + passed + "  Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
