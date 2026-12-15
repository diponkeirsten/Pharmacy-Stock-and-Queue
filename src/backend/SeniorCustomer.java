package backend;

public class SeniorCustomer extends Customer {
    public SeniorCustomer(String customerName, String contact) {
        super(customerName, contact);
    }

    @Override
    public int getPriority() {
        return 1;
    }

    @Override
    public String getCustomerType() {
        return "Senior";
    }
}
