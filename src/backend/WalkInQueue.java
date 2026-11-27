package backend;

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

        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        if (contact == null || contact.isBlank()) {
            throw new IllegalArgumentException("Invalid contact information.");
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
        if (customerType == null || customerType.isBlank()) {
            throw new IllegalArgumentException("Invalid customer type.");
        }
        if (queueStatus == null || queueStatus.isBlank()) {
            throw new IllegalArgumentException("Invalid queue status.");
        }

        this.queueNumber = queueNumber;
        this.customerName = customerName;
        this.contact = contact;
        this.medicineName = medicineName;
        this.brand = brand;
        this.dosage = dosage;
        this.quantity = quantity;
        this.customerType = customerType;
        this.queueStatus = queueStatus;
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