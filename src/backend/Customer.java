package backend;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Customer {
    private String customerName;
    private String contact;

    public Customer (String customerName, String contact) {

        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Invalid customer name.");
        }
        checkContact(contact);
        
        this.customerName = customerName.trim();
        this.contact = contact.trim();
    }

    static void checkContact(String contact) {
        if (contact == null || contact.isBlank()) {
            throw new IllegalArgumentException("Invalid contact information.");
        }
        String text = contact.trim();
        if (!isPhoneNumber(text) && !isEmail(text)) {
            throw new IllegalArgumentException("Invalid contact information. Enter an email or phone number.");
        }
    }

    private static boolean isPhoneNumber(String text) {
        if (text.length() != 11 || !text.startsWith("09")) {
            return false;
        }
        for (char c : text.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isEmail(String text) {
        int at = text.indexOf("@");
        int dot = text.lastIndexOf(".");
        return !text.contains(" ") && !text.contains(",")
                && at > 0 && at == text.lastIndexOf("@")
                && dot >= at + 2 && dot < text.length() - 1;
    }

    public List<Medicine> viewAvailableMedicines(Inventory inventory) {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory is required.");
        }
        return inventory.getAvailableMedicines();
    }

    public Appointment createAppointment(String medicineName, String brand, String dosage,
            int quantity, LocalDate pickupDate, LocalTime pickupTime,
            AppointmentScheduler scheduler, Inventory inventory) {
        if (scheduler == null) {
            throw new IllegalArgumentException("Scheduler is required.");
        }
        Appointment appointment = Appointment.createAppointment(customerName, contact,
                medicineName, brand, dosage, quantity, pickupDate, pickupTime);
        scheduler.confirmAppointment(appointment, inventory);
        return appointment;
    }

    public List<Appointment> viewAppointments(AppointmentScheduler scheduler) {
        if (scheduler == null) {
            throw new IllegalArgumentException("Scheduler is required.");
        }
        List<Appointment> mine = new ArrayList<>();
        for (Appointment appointment : scheduler.getAppointmentList()) {
            if (appointment.getCustomerName().equalsIgnoreCase(customerName)
                    && appointment.getContact().equalsIgnoreCase(contact)) {
                mine.add(appointment);
            }
        }
        return mine;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getContact() {
        return contact;
    }
}
