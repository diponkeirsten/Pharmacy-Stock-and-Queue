package frontend;

import backend.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleMenu {
    public static void main(String[] args) {
        PharmacyApp app = new PharmacyApp("data");
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== RHU Pharmacy Stock & Queue — Log in ===");
            System.out.println("1. Customer");
            System.out.println("2. Staff");
            System.out.println("3. Admin");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        System.out.print("Full name: ");
                        String custName = scanner.nextLine().trim();
                        System.out.print("Contact number or email: ");
                        String contact = scanner.nextLine().trim();
                        if (custName.isEmpty() || contact.isEmpty()) {
                            System.out.println("Error: Name and contact are required.");
                        } else {
                            customerMenu(app, scanner, custName, contact);
                        }
                        break;

                    case "2":
                        System.out.print("Staff name: ");
                        String staffName = scanner.nextLine().trim();
                        System.out.print("Password: ");
                        String staffPass = scanner.nextLine().trim();
                        app.loginStaff(staffName, staffPass);
                        staffMenu(app, scanner);
                        break;

                    case "3":
                        System.out.print("Email: ");
                        String email = scanner.nextLine().trim();
                        System.out.print("Password: ");
                        String adminPass = scanner.nextLine().trim();
                        app.loginAdmin(email, adminPass);
                        adminMenu(app, scanner);
                        break;

                    case "0":
                        scanner.close();
                        return;

                    default:
                        System.out.println("Invalid choice. Enter 0, 1, 2, or 3.");
                        break;
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void adminMenu(PharmacyApp app, Scanner scanner) {
        while (true) {
            System.out.println("\n--- Admin ---");
            System.out.println("1. Register staff");
            System.out.println("2. View staff");
            System.out.println("3. Remove staff");
            System.out.println("0. Log out");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        System.out.print("Staff name: ");
                        String name = scanner.nextLine().trim();
                        System.out.print("Password: ");
                        String pass = scanner.nextLine().trim();
                        app.registerStaff(name, pass);
                        System.out.println("Staff registered.");
                        break;
                    case "2":
                        for (String staffName : app.viewStaff()) {
                            System.out.println(staffName);
                        }
                        break;
                    case "3":
                        System.out.print("Staff name to remove: ");
                        String removeName = scanner.nextLine().trim();
                        app.removeStaff(removeName);
                        System.out.println("Staff removed.");
                        break;
                    case "0":
                        app.logout();
                        return;
                    default:
                        System.out.println("Invalid choice.");
                        break;
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void staffMenu(PharmacyApp app, Scanner scanner) {
        while (true) {
            System.out.println("\n--- Staff ---");
            System.out.println("1. Reports");
            System.out.println("2. Add medicine");
            System.out.println("3. View inventory");
            System.out.println("4. Open appointment slot");
            System.out.println("5. Register walk-in & view queue");
            System.out.println("6. Update walk-in status");
            System.out.println("7. View appointments");
            System.out.println("8. Update appointment status");
            System.out.println("0. Log out");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        for (String alert : app.viewReports()) {
                            System.out.println(alert);
                        }
                        break;

                    case "2":
                        System.out.print("Medicine name: ");
                        String medName = scanner.nextLine().trim();
                        System.out.print("Brand: ");
                        String brand = scanner.nextLine().trim();
                        System.out.print("Dosage: ");
                        String dosage = scanner.nextLine().trim();
                        System.out.print("Quantity: ");
                        int qty = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Expiration date (YYYY-MM-DD): ");
                        LocalDate exp = LocalDate.parse(scanner.nextLine().trim());
                        app.addMedicine(medName, brand, dosage, qty, exp);
                        System.out.println("Medicine added.");
                        break;

                    case "3":
                        for (Medicine m : app.listMedicines()) {
                            System.out.println(m.getMedicineID() + " | " + m.getMedicineName() + " "
                                    + m.getBrand() + " " + m.getDosage() + " | qty " + m.getQuantity()
                                    + " | exp " + m.getExpirationDate());
                        }
                        break;

                    case "4":
                        System.out.print("Slot date and time (YYYY-MM-DDTHH:MM, e.g., 2026-12-15T09:00): ");
                        LocalDateTime slot = LocalDateTime.parse(scanner.nextLine().trim());
                        app.openSlot(slot.toLocalDate(), slot.toLocalTime());
                        System.out.println("Time slot opened.");
                        break;

                    case "5":
                        System.out.print("Customer name: ");
                        String name = scanner.nextLine().trim();
                        System.out.print("Contact: ");
                        String contact = scanner.nextLine().trim();
                        System.out.print("Customer type (Regular/Senior/PWD/Pregnant): ");
                        String type = scanner.nextLine().trim();
                        System.out.print("Medicine name: ");
                        String medicine = scanner.nextLine().trim();
                        System.out.print("Brand: ");
                        String walkBrand = scanner.nextLine().trim();
                        System.out.print("Dosage: ");
                        String walkDosage = scanner.nextLine().trim();
                        System.out.print("Quantity: ");
                        int reqQty = Integer.parseInt(scanner.nextLine().trim());
                        int qNum = app.registerWalkIn(type, name, contact, medicine, walkBrand, walkDosage, reqQty);
                        System.out.println("Registered queue #" + qNum);
                        for (WalkInQueue entry : app.listWalkIns()) {
                            System.out.println("#" + entry.getQueueNumber() + " | " + entry.getCustomerName()
                                    + " (" + entry.getCustomerType() + ") | " + entry.getMedicineName()
                                    + " x" + entry.getQuantity() + " | " + entry.getQueueStatus());
                        }
                        break;

                    case "6":
                        System.out.print("Queue number: ");
                        int queueNumber = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("New status (Waiting / Serving / Completed / Cancelled): ");
                        String walkStatus = scanner.nextLine().trim();
                        app.updateWalkInStatus(queueNumber, walkStatus);
                        System.out.println("Walk-in #" + queueNumber + " updated to " + walkStatus + ".");
                        break;

                    case "7":
                        int idx = 1;
                        for (Appointment appt : app.listAppointments()) {
                            System.out.println("#" + (idx++) + " " + appt.viewAppointment());
                        }
                        break;

                    case "8":
                        System.out.print("Appointment number: ");
                        int apptNum = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("New status (Approved / Ready to Pick-up / Completed): ");
                        String status = scanner.nextLine().trim();
                        app.updateAppointmentStatus(apptNum, status);
                        System.out.println("Appointment updated.");
                        break;

                    case "0":
                        app.logout();
                        return;

                    default:
                        System.out.println("Invalid choice.");
                        break;
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid number format. Please enter digits only.");
            } catch (DateTimeParseException e) {
                System.out.println("Error: Invalid date/time format. Use YYYY-MM-DD or YYYY-MM-DDTHH:MM.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void customerMenu(PharmacyApp app, Scanner scanner, String custName, String contact) {
        while (true) {
            System.out.println("\n--- Customer (" + custName + ") ---");
            System.out.println("1. Available Medicines");
            System.out.println("2. Open Slots");
            System.out.println("3. Book Appointment");
            System.out.println("4. My Appointments");
            System.out.println("0. Log out");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        for (Medicine m : app.listAvailableMedicines()) {
                            System.out.println(m.getMedicineID() + " | " + m.getMedicineName() + " "
                                    + m.getBrand() + " " + m.getDosage() + " | qty " + m.getQuantity()
                                    + " | exp " + m.getExpirationDate());
                        }
                        break;

                    case "2":
                        for (LocalDateTime slot : app.listOpenSlots()) {
                            System.out.println(slot.toString());
                        }
                        break;

                    case "3":
                        System.out.print("Medicine name: ");
                        String med = scanner.nextLine().trim();
                        System.out.print("Brand: ");
                        String brand = scanner.nextLine().trim();
                        System.out.print("Dosage: ");
                        String dosage = scanner.nextLine().trim();
                        System.out.print("Quantity: ");
                        int qty = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Pick-up slot (YYYY-MM-DDTHH:MM): ");
                        LocalDateTime slot = LocalDateTime.parse(scanner.nextLine().trim());
                        String result = app.bookAppointment(custName, contact, med, brand, dosage, qty,
                                slot.toLocalDate(), slot.toLocalTime());
                        System.out.println("Appointment booked: " + result);
                        break;

                    case "4":
                        for (Appointment appt : app.listMyAppointments(custName, contact)) {
                            System.out.println(appt.viewAppointment());
                        }
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice.");
                        break;
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid number format. Please enter digits only.");
            } catch (DateTimeParseException e) {
                System.out.println("Error: Invalid date/time format. Use YYYY-MM-DD or YYYY-MM-DDTHH:MM.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
