package backend;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class PharmacyApp {
    private Inventory inventory = new Inventory();
    private AppointmentScheduler scheduler = new AppointmentScheduler();
    private List<WalkInQueue> walkInQueue = new ArrayList<>();

    public WalkInQueue registerWalkIn(String type, String name, String contact,
            String medicine, String brand, String dosage, int quantity) {
        Customer customer = CustomerFactory.create(type, name, contact);
        return WalkInQueue.registerWalkIn(walkInQueue, customer, medicine, brand, dosage, quantity);
    }

    public List<WalkInQueue> listWaitingQueue() {
        return WalkInQueue.arrangeQueue(walkInQueue);
    }

    public WalkInQueue serveNext() {
        List<WalkInQueue> waiting = WalkInQueue.arrangeQueue(walkInQueue);
        if (waiting.isEmpty()) {
            throw new IllegalArgumentException("No customers are waiting.");
        }
        WalkInQueue next = waiting.get(0);
        next.updateQueueStatus("Completed", inventory);
        return next;
    }

    public Appointment bookAppointment(String name, String contact, String medicine, String brand,
            String dosage, int quantity, LocalDate date, LocalTime time) {
        Customer customer = new Customer(name, contact);
        return customer.createAppointment(medicine, brand, dosage, quantity, date, time,
                scheduler, inventory);
    }

    public List<String> viewReports(Staff staff) {
        return staff.viewReports(inventory);
    }

    public Inventory getInventory() {
        return inventory;
    }

    public AppointmentScheduler getScheduler() {
        return scheduler;
    }
}
