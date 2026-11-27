package backend;

public class Customer {
    private String customerName;
    private String contact;

    public Customer (String customerName, String contact) {

        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Invalid customer name.");
        }
        if (contact == null || contact.isBlank()) {
            throw new IllegalArgumentException("Invalid contact information.");
        }
        
        this.customerName = customerName;
        this.contact = contact;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getContact() {
        return contact;
    }
}
