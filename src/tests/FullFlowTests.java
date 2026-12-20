package tests;

import backend.*;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class FullFlowTests {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String label, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + label);
        } else {
            failed++;
            System.out.println("FAIL  " + label);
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
        String dir = "test_full_flow_data";
        deleteDir(new File(dir));

        PharmacyApp app = new PharmacyApp(dir);
        LocalDate slotDay = LocalDate.now().plusDays(4);

        Admin admin = new Admin("admin@pharmacy.com", "admin123");
        check("REQ 1: Admin canManageStaff is true", admin.canManageStaff());
        check("REQ 1: Admin canManageOperations is false", !admin.canManageOperations());

        app.loginAdmin("admin@pharmacy.com", "admin123");
        app.registerStaff("Elena", "pass123");
        check("REQ 1: Staff registered", app.viewStaff().contains("Elena"));
        app.logout();

        app.loginStaff("Elena", "pass123");
        app.addMedicine("Ibuprofen", "Advil", "200mg", 600, LocalDate.now().plusMonths(12));
        app.addMedicine("Loratadine", "Claritin", "10mg", 20, LocalDate.now().plusDays(15));
        String advilId = app.listMedicines().get(0).getMedicineID();
        app.editMedicine(advilId, "Ibuprofen", "Advil", "200mg", 550, LocalDate.now().plusMonths(12));
        check("REQ 2: Medicine edited to 550", app.listMedicines().get(0).getQuantity() == 550);

        List<String> reports = app.viewReports();
        check("REQ 3: Low stock triggered (<51)", reports.stream().anyMatch(r -> r.startsWith("Low stock")));
        check("REQ 3: Near expiration triggered", reports.stream().anyMatch(r -> r.startsWith("Near expiration")));

        app.openSlot(slotDay, LocalTime.of(10, 0));
        app.bookAppointment("User One", "09170000001", "Ibuprofen", "Advil", "200mg", 5, slotDay, LocalTime.of(10, 0));
        app.bookAppointment("User Two", "09170000002", "Ibuprofen", "Advil", "200mg", 5, slotDay, LocalTime.of(10, 0));
        boolean thirdBlocked = false;
        try {
            app.bookAppointment("User Three", "09170000003", "Ibuprofen", "Advil", "200mg", 5, slotDay, LocalTime.of(10, 0));
        } catch (IllegalArgumentException e) {
            thirdBlocked = true;
        }
        check("REQ 4: 3rd booking in same hour blocked", thirdBlocked);

        app.updateAppointmentStatus(1, "Approved");
        check("REQ 5: Stock unchanged on Approved", app.listMedicines().get(0).getQuantity() == 550);
        app.updateAppointmentStatus(1, "Ready to Pick-up");
        app.updateAppointmentStatus(1, "Completed");
        check("REQ 5: Stock deducted on Completed (545)", app.listMedicines().get(0).getQuantity() == 545);

        int regQ = app.registerWalkIn("Regular", "Carlos", "09180000001", "Ibuprofen", "Advil", "200mg", 2);
        int pwdQ = app.registerWalkIn("PWD", "Marco", "09180000002", "Ibuprofen", "Advil", "200mg", 3);
        List<WalkInQueue> queue = app.listWalkIns();
        check("REQ 6: PWD served before Regular", queue.get(0).getQueueNumber() == pwdQ);
        app.updateWalkInStatus(pwdQ, "Completed");
        check("REQ 6: Stock deducted on walk-in Completed (542)", app.listMedicines().get(0).getQuantity() == 542);

        app.logout();
        boolean blockedAfterLogout = false;
        try {
            app.listMedicines();
        } catch (IllegalStateException e) {
            blockedAfterLogout = true;
        }
        check("REQ 7: Staff actions blocked after logout", blockedAfterLogout);

        PharmacyApp reloaded = new PharmacyApp(dir);
        reloaded.loginStaff("Elena", "pass123");
        check("REQ 8: Reloaded stock is 542", reloaded.listMedicines().get(0).getQuantity() == 542);
        check("REQ 8: Reloaded queue has 2 entries", reloaded.listWalkIns().size() == 2);
        check("REQ 8: Reloaded queue #1 is still Waiting",
                reloaded.listWalkIns().stream().anyMatch(w -> w.getQueueNumber() == regQ && w.getQueueStatus().equals("Waiting")));
        reloaded.logout();

        deleteDir(new File(dir));
        System.out.println("\nPassed: " + passed + "  Failed: " + failed);
        if (failed > 0) System.exit(1);
    }
}
