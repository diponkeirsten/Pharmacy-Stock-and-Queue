package tests;

import backend.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RuleTest {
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

    static class OutOfStockRule implements ReportRule {
        @Override
        public String getName() {
            return "Out of stock";
        }

        @Override
        public boolean matches(Medicine medicine) {
            return medicine.getQuantity() == 0;
        }
    }

    public static void main(String[] args) {
        LocalDate today = LocalDate.now();

        Medicine lowStockMed = new Medicine("MED-1", "Amoxicillin", "Amoxil", "500mg", 5, today.plusMonths(6));
        Medicine highStockMed = new Medicine("MED-2", "Cetirizine", "Zyrtec", "10mg", 100, today.plusMonths(6));
        Medicine nearExpiryMed = new Medicine("MED-3", "Ibuprofen", "Advil", "200mg", 80, today.plusDays(15));
        Medicine farExpiryMed = new Medicine("MED-4", "Paracetamol", "Biogesic", "500mg", 200, today.plusDays(60));
        Medicine expiredMed = new Medicine("MED-5", "Vitamin C", "Ceelin", "100mg", 60, today.minusDays(2));
        Medicine zeroStockMed = new Medicine("MED-6", "Loratadine", "Claritin", "10mg", 0, today.plusMonths(4));

        List<Medicine> sampleList = new ArrayList<>();
        sampleList.add(lowStockMed);
        sampleList.add(highStockMed);
        sampleList.add(nearExpiryMed);
        sampleList.add(farExpiryMed);
        sampleList.add(expiredMed);
        sampleList.add(zeroStockMed);


        ReportRule lowRule = new LowStockRule();
        List<Report> lowReports = Report.generate(sampleList, lowRule);
        check("LowStockRule matches low stock (5) and excludes high stock (100)",
                lowRule.matches(lowStockMed) && !lowRule.matches(highStockMed));
        check("LowStockRule generates 2 reports (qty 5 and qty 0)", lowReports.size() == 2);


        ReportRule nearRule = new NearExpiryRule();
        List<Report> nearReports = Report.generate(sampleList, nearRule);
        check("NearExpiryRule matches medicine expiring in 15 days",
                nearRule.matches(nearExpiryMed) && !nearRule.matches(farExpiryMed));
        check("NearExpiryRule generates 1 report", nearReports.size() == 1);


        ReportRule expiredRule = new ExpiredRule();
        List<Report> expiredReports = Report.generate(sampleList, expiredRule);
        check("ExpiredRule matches only expired medicine",
                expiredRule.matches(expiredMed) && !expiredRule.matches(nearExpiryMed));
        check("ExpiredRule generates 1 report", expiredReports.size() == 1);


        ReportRule outOfStockRule = new OutOfStockRule();
        List<Report> outOfStockReports = Report.generate(sampleList, outOfStockRule);
        check("New OutOfStockRule matches only quantity == 0",
                outOfStockRule.matches(zeroStockMed) && !outOfStockRule.matches(lowStockMed));
        check("Report.generate() runs new OutOfStockRule without backend edits",
                outOfStockReports.size() == 1
                        && outOfStockReports.get(0).getMedicineName().equals("Loratadine"));


        Inventory inv = new Inventory();
        inv.addMedicine("Amoxicillin", "Amoxil", "500mg", 5, today.plusMonths(4));
        inv.addMedicine("Paracetamol", "Biogesic", "500mg", 50, today.plusMonths(6));

        List<ReportRule> customRules = new ArrayList<>();
        customRules.add(outOfStockRule);

        Staff staff = new Staff("Maria", "secret1");
        List<String> staffAlerts = staff.viewReports(inv, customRules);
        check("Staff.viewReports() accepts custom ReportRule list without backend edits",
                staffAlerts.size() == 0);


        boolean refusedExpired = false;
        try {
            inv.addMedicine("Old Med", "Generic", "10mg", 10, today.minusDays(1));
        } catch (IllegalArgumentException e) {
            refusedExpired = true;
        }
        check("Inventory refuses expired medicine on add", refusedExpired);

        boolean refusedZero = false;
        try {
            inv.addMedicine("Empty Med", "Generic", "10mg", 0, today.plusMonths(3));
        } catch (IllegalArgumentException e) {
            refusedZero = true;
        }
        check("Inventory refuses 0 quantity on add", refusedZero);

        System.out.println("\nPassed: " + passed + "  Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
