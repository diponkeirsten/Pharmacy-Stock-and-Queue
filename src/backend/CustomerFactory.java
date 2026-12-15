package backend;

public class CustomerFactory {
    public static Customer create(String type, String customerName, String contact) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Customer type cannot be empty.");
        }
        String normalized = type.trim();
        if (normalized.equalsIgnoreCase("Senior")) {
            return new SeniorCustomer(customerName, contact);
        }
        if (normalized.equalsIgnoreCase("PWD")) {
            return new PwdCustomer(customerName, contact);
        }
        if (normalized.equalsIgnoreCase("Pregnant")) {
            return new PregnantCustomer(customerName, contact);
        }
        if (normalized.equalsIgnoreCase("Regular")) {
            return new Customer(customerName, contact);
        }
        throw new IllegalArgumentException("Invalid customer type.");
    }
}
