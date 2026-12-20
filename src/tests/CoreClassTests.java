package tests;

import backend.*;
import java.io.File;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CoreClassTests {
    static int passed = 0;
    static int failed = 0;

    static LocalDate nextWeek = LocalDate.now().plusDays(7);
    static LocalDate nextYear = LocalDate.now().plusYears(1);
    static LocalDate yesterday = LocalDate.now().minusDays(1);
    static LocalTime nine = LocalTime.of(9, 0);
    static String phone = "09910202015";

    public static void main(String[] args) {
        testAdmin();
        testStaff();
        testCustomer();
        testMedicine();
        testInventory();
        testReport();
        testAppointment();
        testScheduler();
        testWalkInQueue();
        testFileStorage();

        System.out.println();
        System.out.println("Passed: " + passed + "  Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    static void testAdmin() {
        Admin admin = new Admin("admin@rhu.com", "secret");
        check("Admin login works", admin.login("admin@rhu.com", "secret"));
        check("Admin wrong password", !admin.login("admin@rhu.com", "wrong"));
        admin.registerStaff("Son Chaeyoung", "pass");
        check("Staff registered", admin.viewStaff().size() == 1);
        
        try {
            admin.registerStaff("son chaeyoung", "strawberry"); 
            check("Duplicate staff", false);
        } catch (IllegalArgumentException e) {
            check("Duplicate staff (" + e.getMessage() + ")", true);
        }
        admin.removeStaff("Son Chaeyoung");
        check("Staff removed", admin.viewStaff().isEmpty());
        try {
            admin.removeStaff("Myoui Mina");
            check("Remove missing staff", false);
        } catch (IllegalArgumentException e) {
            check("Remove missing staff (" + e.getMessage() + ")", true);
        }

        try {
            new Admin("abc", "secret");
            check("Bad admin email", false);
        } catch (IllegalArgumentException e) {
            check("Bad admin email (" + e.getMessage() + ")", true);
        }
        try {
            new Admin("admin@rhu.com", " ");
            check("Empty admin password", false);
        } catch (IllegalArgumentException e) {
            check("Empty admin password (" + e.getMessage() + ")", true);
        }
    }

    static void testStaff() {
        Staff staff = new Staff("Sana", "pass");
        check("Staff login works", staff.login("Sana", "pass"));
        check("Staff wrong password", !staff.login("Sana", "x"));
        Inventory inventory = new Inventory();
        staff.manageInventory(inventory, "Med", "Brand", "5mg", 10, nextYear);
        check("Staff adds medicine", inventory.getMedicineList().size() == 1);
        check("Staff sees low stock", staff.viewReports(inventory).size() == 1);
        try {
            new Staff("", "pass");
            check("Empty staff name", false);
        } catch (IllegalArgumentException e) {
            check("Empty staff name (" + e.getMessage() + ")", true);
        }
        try {
            staff.viewReports(null);
            check("Null inventory", false);
        } catch (IllegalArgumentException e) {
            check("Null inventory (" + e.getMessage() + ")", true);
        }
    }

    static void testCustomer() {
        Customer customer = new Customer("Jeongyeon", "jeongyeon@gmail.com");
        Inventory inventory = sampleInventory(20);
        AppointmentScheduler scheduler = new AppointmentScheduler();
        scheduler.openSlot(nextWeek, nine);
        check("Customer sees medicine", customer.viewAvailableMedicines(inventory).size() == 1);
        customer.createAppointment("Med", "Brand", "5mg", 5, nextWeek, nine, scheduler, inventory);
        check("Customer sees own appointment", customer.viewAppointments(scheduler).size() == 1);
        check("Other customer sees none", new Customer("Nayeon", phone).viewAppointments(scheduler).isEmpty());
        try {
            new Customer(" ", phone);
            check("Empty customer name", false);
        } catch (IllegalArgumentException e) {
            check("Empty customer name (" + e.getMessage() + ")", true);
        }
        try {
            new Customer("Jeongyeon", "12345");
            check("Bad contact", false);
        } catch (IllegalArgumentException e) {
            check("Bad contact (" + e.getMessage() + ")", true);
        }
    }

    static void testMedicine() {
        Medicine medicine = new Medicine("00001", "Med", "Brand", "5mg", 10, nextYear);
        medicine.updateStock(4);
        check("Stock updated", medicine.getQuantity() == 4);
        try {
            medicine.updateStock(-1);
            check("Negative stock", false);
        } catch (IllegalArgumentException e) {
            check("Negative stock (" + e.getMessage() + ")", true);
        }
        check("Stock unchanged after bad input", medicine.getQuantity() == 4);
        try {
            new Medicine("1", "", "B", "5mg", 1, nextYear);
            check("Empty medicine name", false);
        } catch (IllegalArgumentException e) {
            check("Empty medicine name (" + e.getMessage() + ")", true);
        }
        try {
            new Medicine("1", "M", "B", "5mg", 1, null);
            check("Missing date", false);
        } catch (IllegalArgumentException e) {
            check("Missing date (" + e.getMessage() + ")", true);
        }
        try {
            new Medicine("1", "M", "B", "5mg", 1, LocalDate.of(2027, 2, 30));
            check("Impossible date", false);
        } catch (DateTimeException e) {
            check("Impossible date (" + e.getMessage() + ")", true);
        }
    }

    static void testInventory() {
        Inventory inventory = sampleInventory(10);
        inventory.addMedicine("med", "brand", "5MG", 5, nextYear);
        check("Matching medicine merged", inventory.getMedicineList().size() == 1);
        inventory.addQuantity("Med", "Brand", "5mg", 5, nextYear);
        check("Quantity added", inventory.getMedicineList().get(0).getQuantity() == 20);
        inventory.getMedicineList().get(0).updateStock(0);
        check("Copies protect stock", inventory.getMedicineList().get(0).getQuantity() == 20);
        // read the ID from the record, so any ID format works
        String id = inventory.getMedicineList().get(0).getMedicineID();
        inventory.editMedicine(id, "Med", "Brand", "10mg", 30, nextYear);
        check("Medicine edited", inventory.getAvailableMedicines().get(0).getDosage().equals("10mg"));
        try {
            inventory.addMedicine("M", "B", "1mg", 1, yesterday);
            check("Expired medicine", false);
        } catch (IllegalArgumentException e) {
            check("Expired medicine (" + e.getMessage() + ")", true);
        }
        try {
            inventory.addQuantity("Med", "Brand", "10mg", -1, nextYear);
            check("Negative quantity", false);
        } catch (IllegalArgumentException e) {
            check("Negative quantity (" + e.getMessage() + ")", true);
        }
        try {
            inventory.editMedicine(id, "", "B", "1mg", 1, nextYear);
            check("Bad edit", false);
        } catch (IllegalArgumentException e) {
            check("Bad edit (" + e.getMessage() + ")", true);
        }
        inventory.deleteMedicine(id);
        check("Medicine deleted", inventory.getMedicineList().isEmpty());
        try {
            inventory.deleteMedicine(id);
            check("Delete missing medicine", false);
        } catch (IllegalArgumentException e) {
            check("Delete missing medicine (" + e.getMessage() + ")", true);
        }
    }

    static void testReport() {
        List<Medicine> list = new ArrayList<>();
        list.add(new Medicine("1", "Low", "B", "5mg", 50, nextYear));
        list.add(new Medicine("2", "Near", "B", "5mg", 51, nextWeek));
        list.add(new Medicine("3", "Old", "B", "5mg", 51, yesterday));
        check("Low stock below 51", Report.generate(list, new LowStockRule()).size() == 1);
        check("Near expiration", Report.generate(list, new NearExpiryRule()).size() == 1);
        check("Expired", Report.generate(list, new ExpiredRule()).size() == 1);
        try {
            Report.generate(null, new ExpiredRule());
            check("Null report list", false);
        } catch (IllegalArgumentException e) {
            check("Null report list (" + e.getMessage() + ")", true);
        }
        try {
            new Report("1", "M", "B", "5mg", -1, nextYear);
            check("Negative report quantity", false);
        } catch (IllegalArgumentException e) {
            check("Negative report quantity (" + e.getMessage() + ")", true);
        }
    }

    static void testAppointment() {
        Inventory inventory = sampleInventory(10);
        Appointment appointment = Appointment.createAppointment("Momo", phone, "Med", "Brand", "5mg",
                4, nextWeek, nine);
        check("Starts as Pending", appointment.getStatus().equals("Pending"));
        try {
            appointment.updateStatus("Completed", inventory);
            check("Skip a status", false);
        } catch (IllegalArgumentException e) {
            check("Skip a status (" + e.getMessage() + ")", true);
        }
        appointment.updateStatus("Approved", inventory);
        appointment.updateStatus("Ready to Pick-up", inventory);
        check("No deduction yet", inventory.getMedicineList().get(0).getQuantity() == 10);
        appointment.updateStatus("Completed", inventory);
        check("Stock deducted", inventory.getMedicineList().get(0).getQuantity() == 6);
        check("Appointment details", appointment.viewAppointment().contains("Completed"));
        try {
            appointment.updateStatus("Completed", inventory);
            check("Complete twice", false);
        } catch (IllegalArgumentException e) {
            check("Complete twice (" + e.getMessage() + ")", true);
        }
        try {
            Appointment.createAppointment("Momo", phone, "Med", "Brand", "5mg", 0, nextWeek, nine);
            check("Zero quantity", false);
        } catch (IllegalArgumentException e) {
            check("Zero quantity (" + e.getMessage() + ")", true);
        }
    }

    static void testScheduler() {
        Inventory inventory = sampleInventory(100);
        AppointmentScheduler scheduler = new AppointmentScheduler();
        try {
            scheduler.openSlot(yesterday, nine);
            check("Past slot", false);
        } catch (IllegalArgumentException e) {
            check("Past slot (" + e.getMessage() + ")", true);
        }
        try {
            scheduler.confirmAppointment(booking(nine), inventory);
            check("Closed slot", false);
        } catch (IllegalArgumentException e) {
            check("Closed slot (" + e.getMessage() + ")", true);
        }

        AppointmentScheduler oneHour = new AppointmentScheduler();
        oneHour.openSlot(nextWeek, nine);
        oneHour.confirmAppointment(booking(nine), inventory);
        oneHour.confirmAppointment(booking(nine), inventory);
        try {
            oneHour.confirmAppointment(booking(nine), inventory);
            check("Third in one hour", false);
        } catch (IllegalArgumentException e) {
            check("Third in one hour (" + e.getMessage() + ")", true);
        }


        for (int hour = 8; hour < 16; hour++) {
            LocalTime time = LocalTime.of(hour, 0);
            scheduler.openSlot(nextWeek, time);
            scheduler.confirmAppointment(booking(time), inventory);
            scheduler.confirmAppointment(booking(time), inventory);
        }
        check("16 saved", scheduler.getAppointmentList().size() == 16);
        scheduler.openSlot(nextWeek, LocalTime.of(16, 0));
        try {
            scheduler.confirmAppointment(booking(LocalTime.of(16, 0)), inventory);
            check("17th in one day", false);
        } catch (IllegalArgumentException e) {
            check("17th in one day (" + e.getMessage() + ")", true);
        }
        check("Date is full", !scheduler.checkAvailableDate(nextWeek));
        check("Calendar is empty", scheduler.displayCalendar().isEmpty());
        try {
            scheduler.getAppointment(17);
            check("Wrong number", false);
        } catch (IllegalArgumentException e) {
            check("Wrong number (" + e.getMessage() + ")", true);
        }
    }

    static void testWalkInQueue() {
        Inventory inventory = sampleInventory(10);
        List<WalkInQueue> queue = new ArrayList<>();
        WalkInQueue regular = WalkInQueue.registerWalkIn(queue, CustomerFactory.create("Regular", "Jihyo", phone), "Med", "Brand", "5mg", 2);
        WalkInQueue senior = WalkInQueue.registerWalkIn(queue, CustomerFactory.create("Senior", "Dahyun", phone), "Med", "Brand", "5mg", 2);
        check("Queue numbers", regular.getQueueNumber() == 1 && senior.getQueueNumber() == 2);
        check("Priority first", WalkInQueue.arrangeQueue(queue).get(0) == senior);
        senior.updateQueueStatus("Completed", inventory);
        check("Walk-in deducts stock", inventory.getMedicineList().get(0).getQuantity() == 8);
        check("History kept", queue.size() == 2);
        try {
            senior.updateQueueStatus("Completed", inventory);
            check("Complete walk-in twice", false);
        } catch (IllegalArgumentException e) {
            check("Complete walk-in twice (" + e.getMessage() + ")", true);
        }
        try {
            WalkInQueue.registerWalkIn(queue, CustomerFactory.create("VIP", "Tzuyu", phone), "Med", "Brand", "5mg", 1);
            check("Bad customer type", false);
        } catch (IllegalArgumentException e) {
            check("Bad customer type (" + e.getMessage() + ")", true);
        }
        check("Bad entry not added", queue.size() == 2);
    }

    static void testFileStorage() {
        File testFile = new File("test_storage.csv");
        testFile.delete();   // start without an old test file
        FileStorage storage = new FileStorage("test_storage.csv");
        try {
            new FileStorage("");
            check("Empty file name", false);
        } catch (IllegalArgumentException e) {
            check("Empty file name (" + e.getMessage() + ")", true);
        }
        storage.createFile();
        check("File created", storage.checkFileExists());
        storage.saveData(List.of("one", "two"));
        storage.updateData(0, "first");
        storage.deleteData(1);
        check("Data saved and changed", storage.loadData().equals(List.of("first")));
        try {
            storage.deleteData(5);
            check("Bad index", false);
        } catch (IllegalArgumentException e) {
            check("Bad index (" + e.getMessage() + ")", true);
        }
        try {
            storage.updateData(0, "");
            check("Empty record", false);
        } catch (IllegalArgumentException e) {
            check("Empty record (" + e.getMessage() + ")", true);
        }
        testFile.delete();
    }


    static Inventory sampleInventory(int quantity) {
        Inventory inventory = new Inventory();
        inventory.addMedicine("Med", "Brand", "5mg", quantity, nextYear);
        return inventory;
    }

    static Appointment booking(LocalTime time) {
        return Appointment.createAppointment("Momo", phone, "Med", "Brand", "5mg", 1, nextWeek, time);
    }

    static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }
}
