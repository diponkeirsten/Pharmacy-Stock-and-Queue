package backend;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AppointmentScheduler {
    private final int maxAppointmentPerDay = 16;
    private final int maxAppointmentPerHour = 2;
    private final List<Appointment> appointmentList = new ArrayList<>();
    private final List<LocalDateTime> openSlots = new ArrayList<>();

    public void openSlot(LocalDate date, LocalTime time) {
        checkNotPast(date, time);
        LocalDateTime slot = LocalDateTime.of(date, time);
        if (openSlots.contains(slot)) {
            throw new IllegalArgumentException("The slot is already open.");
        }
        openSlots.add(slot);
    }

    public List<LocalDateTime> getAllSlots() {
        List<LocalDateTime> all = new ArrayList<>(openSlots);
        Collections.sort(all);
        return all;
    }

    public List<LocalDateTime> displayCalendar() {
        List<LocalDateTime> calendar = new ArrayList<>();
        for (LocalDateTime slot : openSlots) {
            if (checkAvailableTime(slot.toLocalDate(), slot.toLocalTime())) {
                calendar.add(slot);
            }
        }
        Collections.sort(calendar);
        return calendar;
    }

    public boolean checkAvailableDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Invalid pickup date.");
        }
        for (LocalDateTime slot : displayCalendar()) {
            if (slot.toLocalDate().equals(date)) {
                return true;
            }
        }
        return false;
    }

    public boolean checkAvailableTime(LocalDate date, LocalTime time) {
        if (date == null || time == null) {
            throw new IllegalArgumentException("Date and time are required.");
        }
        LocalDateTime slot = LocalDateTime.of(date, time);
        return openSlots.contains(slot)
                && !slot.isBefore(LocalDateTime.now())
                && countByDay(date) < maxAppointmentPerDay
                && countByHour(date, time.getHour()) < maxAppointmentPerHour;
    }

    public void validateAppointment(Appointment appointment, Inventory inventory) {
        if (appointment == null || inventory == null) {
            throw new IllegalArgumentException("Appointment and inventory are required.");
        }
        if (appointmentList.contains(appointment)) {
            throw new IllegalArgumentException("Appointment is already saved.");
        }
        if (!appointment.getStatus().equalsIgnoreCase("Pending")) {
            throw new IllegalArgumentException("A new appointment must be Pending.");
        }
        LocalDate date = appointment.getPickupDate();
        LocalTime time = appointment.getPickupTime();
        checkNotPast(date, time);

        if (!openSlots.contains(LocalDateTime.of(date, time))) {
            throw new IllegalArgumentException("That date and time is not open for booking.");
        }
        if (countByDay(date) >= maxAppointmentPerDay) {
            throw new IllegalArgumentException("This date is full. Choose another date.");
        }
        if (countByHour(date, time.getHour()) >= maxAppointmentPerHour) {
            throw new IllegalArgumentException("This hour is full. Choose another time.");
        }
        long available = inventory.getAvailableQuantity(appointment.getMedicineName(),
                appointment.getBrand(), appointment.getDosage(), date);
        if (appointment.getQuantity() > available) {
            throw new IllegalArgumentException("Insufficient medicine stock.");
        }
    }

    public void confirmAppointment(Appointment appointment, Inventory inventory) {
        validateAppointment(appointment, inventory);
        appointmentList.add(appointment);
    }

    void addSavedAppointment(Appointment appointment) {
        if (appointment != null && !appointmentList.contains(appointment)) {
            appointmentList.add(appointment);
        }
    }

    public Appointment getAppointment(int number) {
        if (number < 1 || number > appointmentList.size()) {
            throw new IllegalArgumentException("Appointment not found.");
        }
        return appointmentList.get(number - 1);
    }

    public List<Appointment> getAppointmentList() { return new ArrayList<>(appointmentList); }
    public int getMaxAppointmentPerDay() { return maxAppointmentPerDay; }
    public int getMaxAppointmentPerHour() { return maxAppointmentPerHour; }

    private void checkNotPast(LocalDate date, LocalTime time) {
        if (date == null) {
            throw new IllegalArgumentException("Enter a valid pickup date.");
        }
        if (time == null) {
            throw new IllegalArgumentException("Enter a valid pickup time.");
        }
        if (LocalDateTime.of(date, time).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Pickup schedule cannot be in the past.");
        }
    }

    private int countByDay(LocalDate date) {
        int count = 0;
        for (Appointment appointment : appointmentList) {
            if (appointment.getPickupDate().equals(date)) {
                count++;
            }
        }
        return count;
    }

    private int countByHour(LocalDate date, int hour) {
        int count = 0;
        for (Appointment appointment : appointmentList) {
            if (appointment.getPickupDate().equals(date)
                    && appointment.getPickupTime().getHour() == hour) {
                count++;
            }
        }
        return count;
    }
}
