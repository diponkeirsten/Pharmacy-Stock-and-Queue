package backend;

import java.util.ArrayList;
import java.util.List;

public class WalkInQueue {
    private final int queueNumber;
    private final String medicineName;
    private final String brand;
    private final String dosage;
    private final int quantity;
    private String queueStatus;
    private final Customer customer;

    public WalkInQueue(int queueNumber, Customer customer, String medicineName, String brand,
            String dosage, int quantity, String queueStatus) {
        if (queueNumber <= 0) {
            throw new IllegalArgumentException("Invalid queue number.");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Customer is required.");
        }
        if (medicineName == null || medicineName.isBlank()) {
            throw new IllegalArgumentException("Medicine cannot be empty.");
        }
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Brand cannot be empty.");
        }
        if (dosage == null || dosage.isBlank()) {
            throw new IllegalArgumentException("Dosage cannot be empty.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity.");
        }
        this.queueNumber = queueNumber;
        this.customer = customer;
        this.medicineName = medicineName.trim();
        this.brand = brand.trim();
        this.dosage = dosage.trim();
        this.quantity = quantity;
        this.queueStatus = normalizeStatus(queueStatus);
    }

    private static String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Invalid queue status.");
        }
        String clean = status.trim();
        if (clean.equalsIgnoreCase("Waiting")) return "Waiting";
        if (clean.equalsIgnoreCase("Serving")) return "Serving";
        if (clean.equalsIgnoreCase("Completed")) return "Completed";
        if (clean.equalsIgnoreCase("Cancelled")) return "Cancelled";
        throw new IllegalArgumentException("Invalid queue status.");
    }

    public static WalkInQueue registerWalkIn(List<WalkInQueue> queue, Customer customer,
            String medicineName, String brand, String dosage, int quantity) {
        int number = generateQueueNumber(queue);
        WalkInQueue entry = new WalkInQueue(number, customer, medicineName, brand, dosage, quantity, "Waiting");
        queue.add(entry);
        return entry;
    }

    public static int generateQueueNumber(List<WalkInQueue> queue) {
        if (queue == null) {
            throw new IllegalArgumentException("Queue is required.");
        }
        int highest = 0;
        for (WalkInQueue entry : queue) {
            highest = Math.max(highest, entry.getQueueNumber());
        }
        return highest + 1;
    }

    public int assignPriority() {
        return customer.getPriority();
    }

    public static List<WalkInQueue> arrangeQueue(List<WalkInQueue> queue) {
        if (queue == null) {
            throw new IllegalArgumentException("Queue is required.");
        }
        List<WalkInQueue> arranged = new ArrayList<>();
        for (WalkInQueue entry : queue) {
            if (entry.getQueueStatus().equalsIgnoreCase("Waiting")) {
                int position = 0;
                while (position < arranged.size() && isServedBefore(arranged.get(position), entry)) {
                    position++;
                }
                arranged.add(position, entry);
            }
        }
        return arranged;
    }

    private static boolean isServedBefore(WalkInQueue first, WalkInQueue second) {
        if (first.assignPriority() != second.assignPriority()) {
            return first.assignPriority() < second.assignPriority();
        }
        return first.getQueueNumber() <= second.getQueueNumber();
    }

    public void updateQueueStatus(String newStatus, Inventory inventory) {
        String clean = normalizeStatus(newStatus);
        if ("Completed".equalsIgnoreCase(queueStatus) || "Cancelled".equalsIgnoreCase(queueStatus)) {
            throw new IllegalArgumentException("Transaction is already finalized.");
        }
        if ("Completed".equalsIgnoreCase(clean)) {
            if (inventory == null) {
                throw new IllegalArgumentException("Inventory is required.");
            }
            inventory.deductStock(medicineName, brand, dosage, quantity);
        }
        this.queueStatus = clean;
    }

    public int getQueueNumber() { 
        return queueNumber; 
    }
    public Customer getCustomer() {
        return customer; 
    }
    public String getCustomerName() { 
        return customer.getCustomerName(); 
    }
    public String getContact() { 
        return customer.getContact(); 
    }
    public String getMedicineName() { 
        return medicineName; 
    }
    public String getBrand() { 
        return brand; 
    }
    public String getDosage() { 
        return dosage; }
    public int getQuantity() { 
        return quantity; 
    }
    public String getCustomerType() { 
        return customer.getCustomerType(); 
    }
    public String getQueueStatus() { 
        return queueStatus; 
    }
}
