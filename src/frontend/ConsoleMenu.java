package frontend;

import backend.Appointment;
import backend.AppointmentScheduler;
import backend.Inventory;
import backend.Medicine;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    static Scanner input = new Scanner(System.in);
    static Inventory inventory = new Inventory();
    static AppointmentScheduler scheduler = new AppointmentScheduler();

    public static void main(String[] args) {
        String choice = "";

        while (!choice.equals("0")) {
            showMenu();
            choice = ask("\nEnter choice");
            handleChoice(choice);
        }
    }

    static void showMenu() {
        System.out.println();
        System.out.println("===== PHARMACY MENU =====");
        System.out.println("1. Add Medicine");
        System.out.println("2. Open Appointment Slot");
        System.out.println("3. View Appointment Slots");
        System.out.println("4. Book Appointment");
        System.out.println("5. Update Appointment Status");
        System.out.println("6. View Inventory");
        System.out.println("7. View Appointments");
        System.out.println("0. Exit");
    }

    static void handleChoice(String choice) {
        System.out.println();
        try {
            switch (choice) {
                case "1":
                    addMedicine();
                    break;
                case "2":
                    openSlot();
                    break;
                case "3":
                    viewSlots();
                    break;
                case "4":
                    bookAppointment();
                    break;
                case "5":
                    updateStatus();
                    break;
                case "6":
                    viewInventory();
                    break;
                case "7":
                    viewAppointments();
                    break;
                case "0":
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("\nError: " + e.getMessage());
        }
    }

    static void addMedicine() {
        String name = ask("Medicine name");
        String brand = ask("Brand");
        String dosage = ask("Dosage");
        int quantity = askNumber("Quantity");
        LocalDate expirationDate = askDate("Expiration date (YYYY-MM-DD)");

        inventory.addMedicine(name, brand, dosage, quantity, expirationDate);
        System.out.println("\nMedicine saved.");
    }

    static void openSlot() {
        LocalDate date = askDate("Date (YYYY-MM-DD)");
        LocalTime time = askTime("Time (HH:MM)");

        scheduler.openSlot(date, time);
        System.out.println("\nSlot opened.");
    }

    static void viewSlots() {
        List<LocalDateTime> slots = scheduler.displayCalendar();
        if (slots.isEmpty()) {
            System.out.println("No available slots.");
        }
        for (LocalDateTime slot : slots) {
            System.out.println(slot.toLocalDate() + " " + slot.toLocalTime());
        }
    }

    static void bookAppointment() {
        String customerName = ask("Customer name");
        String contact = ask("Contact (phone number or email)");
        String name = ask("Medicine name");
        String brand = ask("Brand");
        String dosage = ask("Dosage");
        int quantity = askNumber("Quantity");
        LocalDate date = askDate("Pickup date (YYYY-MM-DD)");
        LocalTime time = askTime("Pickup time (HH:MM)");

        Appointment appointment = Appointment.createAppointment(customerName, contact,
                name, brand, dosage, quantity, date, time);
        scheduler.confirmAppointment(appointment, inventory);
        System.out.println("\nAppointment booked.");
    }

    static void updateStatus() {
        if (scheduler.getAppointmentList().isEmpty()) {
            System.out.println("No appointments yet.");
            return;
        }
        viewAppointments();
        System.out.println();
        int number = askNumber("Appointment number");
        String status = ask("New status (Approved / Ready to Pick-up / Completed)");

        scheduler.getAppointment(number).updateStatus(status, inventory);
        System.out.println("\nStatus updated.");
    }

    static void viewInventory() {
        List<Medicine> medicines = inventory.getMedicineList();
        if (medicines.isEmpty()) {
            System.out.println("Inventory is empty.");
        }
        for (Medicine medicine : medicines) {
            System.out.println(medicine.getMedicineID() + " | " + medicine.getMedicineName()
                    + " | " + medicine.getBrand() + " | " + medicine.getDosage()
                    + " | Qty: " + medicine.getQuantity()
                    + " | Expires: " + medicine.getExpirationDate());
        }
    }

    static void viewAppointments() {
        List<Appointment> list = scheduler.getAppointmentList();
        if (list.isEmpty()) {
            System.out.println("No appointments yet.");
        }
        for (int i = 0; i < list.size(); i++) {
            System.out.println((i + 1) + ". " + list.get(i).viewAppointment());
        }
    }

    static String ask(String label) {
        System.out.print(label + ": ");
        return input.nextLine().trim();
    }

    static int askNumber(String label) {
        try {
            return Integer.parseInt(ask(label));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a whole number.");
        }
    }

    static LocalDate askDate(String label) {
        try {
            return LocalDate.parse(ask(label));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date. Use YYYY-MM-DD format.");
        }
    }

    static LocalTime askTime(String label) {
        try {
            return LocalTime.parse(ask(label));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid time. Use 24-hour time in HH:MM format.");
        }
    }
}
