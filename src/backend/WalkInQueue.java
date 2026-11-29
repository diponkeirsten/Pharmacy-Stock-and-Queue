package backend;

import java.util.ArrayList;
import java.util.List;

public class WalkInQueue {
    private int queueNumber;
    private String customerName;
    private String contact;
    private String medicineName;
    private String brand;
    private String dosage;
    private int quantity;
    private String customerType;
    private String queueStatus;

    public WalkInQueue (int queueNumber, String customerName, String contact, String medicineName, String brand, 
        String dosage, int quantity, String customerType, String queueStatus) {

        if (queueNumber <= 0) {
            throw new IllegalArgumentException("Invalid queue number.");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        Customer.checkContact(contact);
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
        if (customerType == null || customerType.isBlank()) {
            throw new IllegalArgumentException("Invalid customer type.");
        }
        if (queueStatus == null || queueStatus.isBlank()) {
            throw new IllegalArgumentException("Invalid queue status.");
        }
        if (!customerType.trim().equalsIgnoreCase("Regular")
                && !customerType.trim().equalsIgnoreCase("Senior")
                && !customerType.trim().equalsIgnoreCase("PWD")
                && !customerType.trim().equalsIgnoreCase("Pregnant")) {
            throw new IllegalArgumentException("Invalid customer type. Must be Regular, Senior, PWD, or Pregnant.");
        }
        if (!queueStatus.trim().equalsIgnoreCase("Waiting")
                && !queueStatus.trim().equalsIgnoreCase("Completed")) {
            throw new IllegalArgumentException("Invalid queue status.");
        }

        this.queueNumber = queueNumber;
        this.customerName = customerName.trim();
        this.contact = contact.trim();
        this.medicineName = medicineName.trim();
        this.brand = brand.trim();
        this.dosage = dosage.trim();
        this.quantity = quantity;
        this.customerType = customerType.trim();
        this.queueStatus = queueStatus.trim();
    }


    public static WalkInQueue registerWalkIn(List<WalkInQueue> queue, String customerName, String contact,
            String medicineName, String brand, String dosage, int quantity, String customerType) {
        int number = generateQueueNumber(queue);
        WalkInQueue entry = new WalkInQueue(number, customerName, contact, medicineName, brand,
                dosage, quantity, customerType, "Waiting");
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
        if (customerType.equalsIgnoreCase("Regular")) {
            return 2;
        } else {
            return 1;
        }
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
        if (newStatus == null || !newStatus.trim().equalsIgnoreCase("Completed")) {
            throw new IllegalArgumentException("The next status must be Completed.");
        }
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory is required.");
        }
        if (queueStatus.equalsIgnoreCase("Completed")) {
            throw new IllegalArgumentException("Transaction is already completed.");
        }
        inventory.deductStock(medicineName, brand, dosage, quantity);
        queueStatus = "Completed";
    }

    public int getQueueNumber() {
        return queueNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getContact() {
        return contact;
    }

    public String getMedicineName() {
        return medicineName;
    } 

    public String getBrand() {
        return brand;
    }

    public String getDosage() {
        return dosage;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getCustomerType() {
        return customerType;
    }

    public String getQueueStatus() {
        return queueStatus;
    }

}