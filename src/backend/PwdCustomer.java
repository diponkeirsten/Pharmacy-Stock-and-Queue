package backend;

public class PwdCustomer extends Customer {
    public PwdCustomer(String customerName, String contact) {
        super(customerName, contact);
    }

    @Override
    public int getPriority() {
        return 1;
    }

    @Override
    public String getCustomerType() {
        return "PWD";
    }
}
