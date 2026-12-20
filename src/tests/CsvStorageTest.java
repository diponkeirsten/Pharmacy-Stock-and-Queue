package tests;

import backend.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CsvStorageTest {
    static int passed = 0;
    static int failed = 0;

    static void check(String label, boolean ok) {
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
        String csvName = "test_medicines.csv";
        File csvFile = new File(csvName);
        csvFile.delete();

        String dataDir = "test_csv_storage_dir";
        deleteDir(new File(dataDir));

        PharmacyApp app = new PharmacyApp(new FileStorage(csvName));
        check("missing CSV starts with 0 medicines", app.listAvailableMedicines().isEmpty());

        app.loginAdmin("admin@pharmacy.com", "admin123");
        app.registerStaff("Maria", "secret1");
        app.logout();
        app.loginStaff("Maria", "secret1");

        boolean blockedComma = false;
        try {
            app.addMedicine("Vitamin B, Forte", "Unilab", "tablet", 50, LocalDate.now().plusMonths(6));
        } catch (IllegalArgumentException e) {
            blockedComma = true;
        }
        check("comma in medicine details is rejected", blockedComma);

        app.addMedicine("Paracetamol", "Biogesic", "500mg", 200, LocalDate.now().plusMonths(8));
        app.addMedicine("Amoxicillin", "Amoxil", "250mg", 30, LocalDate.now().plusMonths(6));

        PharmacyApp nextRun = new PharmacyApp(new FileStorage(csvName));
        List<Medicine> reloaded = nextRun.listAvailableMedicines();
        check("CSV file created on disk", csvFile.isFile());
        check("saved CSV records reload in next run", reloaded.size() == 2
                && reloaded.get(0).getMedicineName().equals("Paracetamol")
                && reloaded.get(0).getBrand().equals("Biogesic")
                && reloaded.get(0).getDosage().equals("500mg")
                && reloaded.get(0).getQuantity() == 200);

        PharmacyApp dirApp = new PharmacyApp(dataDir);
        dirApp.loginAdmin("admin@pharmacy.com", "admin123");
        dirApp.registerStaff("Maria", "secret1");
        dirApp.logout();
        dirApp.loginStaff("Maria", "secret1");
        dirApp.addMedicine("Cetirizine", "Allerkid", "10mg", 45, LocalDate.now().plusMonths(5));
        dirApp.logout();

        PharmacyApp dirReloaded = new PharmacyApp(dataDir);
        check("directory mode reloads medicines.csv", dirReloaded.listAvailableMedicines().size() == 1
                && dirReloaded.listAvailableMedicines().get(0).getQuantity() == 45);

        String badName = "bad_medicines.csv";
        FileStorage badFile = new FileStorage(badName);
        badFile.createFile();
        List<String> damagedRows = new ArrayList<>();
        damagedRows.add("Paracetamol,Biogesic,500mg");
        badFile.saveData(damagedRows);

        boolean caughtDamaged = false;
        String errorMessage = "";
        try {
            new PharmacyApp(badFile);
        } catch (IllegalStateException e) {
            caughtDamaged = true;
            errorMessage = e.getMessage();
        }
        check("damaged CSV file throws clear message",
                caughtDamaged && errorMessage.contains(badName));

        csvFile.delete();
        new File(badName).delete();
        deleteDir(new File(dataDir));

        System.out.println("\nPassed: " + passed + "  Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
