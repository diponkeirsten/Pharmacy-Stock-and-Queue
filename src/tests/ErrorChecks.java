package tests;

import backend.PharmacyApp;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;

public class ErrorChecks {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String what, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + what);
        } else {
            failed++;
            System.out.println("FAIL  " + what);
        }
    }

    private static void checkRefused(String what, Runnable action) {
        try {
            action.run();
            check(what, false);
        } catch (IllegalArgumentException | IllegalStateException e) {
            boolean hasMessage = e.getMessage() != null && !e.getMessage().isBlank();
            check(what + ": " + e.getMessage(), hasMessage);
        } catch (Exception e) {
            check(what + " (unexpected " + e.getClass().getSimpleName() + ")", false);
        }
    }

    private static void deleteDir(File dir) {
        if (!dir.exists()) return;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) deleteDir(f);
        }
        dir.delete();
    }

    public static void main(String[] args) {
        String dir = "test_error_data";
        deleteDir(new File(dir));

        PharmacyApp app = new PharmacyApp(dir);
        LocalDate future = LocalDate.now().plusDays(3);

        checkRefused("wrong admin password", () ->
                app.loginAdmin("admin@pharmacy.com", "wrong"));
        checkRefused("staff action before login", () ->
                app.listMedicines());
        checkRefused("admin action before login", () ->
                app.viewStaff());

        app.loginAdmin("admin@pharmacy.com", "admin123");
        checkRefused("register blank staff", () ->
                app.registerStaff("", "1234"));
        app.registerStaff("Maria", "secret1");
        checkRefused("duplicate staff name", () ->
                app.registerStaff("Maria", "secret2"));
        checkRefused("remove missing staff", () ->
                app.removeStaff("Ghost"));
        app.logout();

        checkRefused("wrong staff password", () ->
                app.loginStaff("Maria", "wrong"));
        app.loginStaff("Maria", "secret1");

        checkRefused("quantity 0 refused", () ->
                app.addMedicine("Paracetamol", "Biogesic", "500mg", 0, future));
        checkRefused("negative quantity refused", () ->
                app.addMedicine("Paracetamol", "Biogesic", "500mg", -5, future));
        checkRefused("expired medicine refused", () ->
                app.addMedicine("Paracetamol", "Biogesic", "500mg", 10, LocalDate.now().minusDays(1)));
        checkRefused("comma in medicine name refused", () ->
                app.addMedicine("Para,cetamol", "Biogesic", "500mg", 10, future));

        app.addMedicine("Paracetamol", "Biogesic", "500mg", 20, future);
        String medId = app.listMedicines().get(0).getMedicineID();
        checkRefused("comma in editMedicine refused", () ->
                app.editMedicine(medId, "Para,cetamol", "Biogesic", "500mg", 20, future));

        checkRefused("past slot refused", () ->
                app.openSlot(LocalDate.now().minusDays(1), LocalTime.of(9, 0)));
        app.openSlot(future, LocalTime.of(9, 0));
        checkRefused("duplicate slot refused", () ->
                app.openSlot(future, LocalTime.of(9, 0)));

        checkRefused("invalid customer contact", () ->
                app.bookAppointment("Ana", "123", "Paracetamol", "Biogesic", "500mg", 1, future, LocalTime.of(9, 0)));
        checkRefused("unopened slot booking", () ->
                app.bookAppointment("Ana", "09171234567", "Paracetamol", "Biogesic", "500mg", 1, future, LocalTime.of(10, 0)));
        checkRefused("booking exceeds stock", () ->
                app.bookAppointment("Ana", "09171234567", "Paracetamol", "Biogesic", "500mg", 500, future, LocalTime.of(9, 0)));

        app.bookAppointment("Ana", "09171234567", "Paracetamol", "Biogesic", "500mg", 2, future, LocalTime.of(9, 0));
        checkRefused("skip appointment status Pending -> Completed", () ->
                app.updateAppointmentStatus(1, "Completed"));

        checkRefused("walk-in nonexistent medicine", () ->
                app.registerWalkIn("Regular", "Ben", "09181234567", "Unknown", "Brand", "10mg", 1));
        checkRefused("walk-in exceeds stock", () ->
                app.registerWalkIn("Regular", "Ben", "09181234567", "Paracetamol", "Biogesic", "500mg", 5000));
        checkRefused("walk-in invalid customer type", () ->
                app.registerWalkIn("VIP", "Ben", "09181234567", "Paracetamol", "Biogesic", "500mg", 1));

        app.logout();
        deleteDir(new File(dir));
        System.out.println("\nPassed: " + passed + "  Failed: " + failed);
        if (failed > 0) System.exit(1);
    }
}
