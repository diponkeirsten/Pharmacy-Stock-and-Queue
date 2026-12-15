package backend;

public class PregnantCustomer extends Customer {
    public PregnantCustomer(String customerName, String contact) {
        super(customerName, contact);
    }

    @Override
    public int getPriority() {
        return 1;
    }

    @Override
    public String getCustomerType() {
        return "Pregnant";
    }
}
