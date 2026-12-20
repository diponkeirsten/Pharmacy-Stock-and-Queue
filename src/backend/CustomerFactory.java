package backend;

import java.util.ArrayList;
import java.util.List;

public class CustomerFactory {
    public interface CustomerMaker {
        Customer make(String customerName, String contact);
    }

    private static final List<String> typeNames = new ArrayList<>();
    private static final List<CustomerMaker> makers = new ArrayList<>();

    static {
        register("Regular", (name, contact) -> new Customer(name, contact));
        register("Senior", (name, contact) -> new SeniorCustomer(name, contact));
        register("PWD", (name, contact) -> new PwdCustomer(name, contact));
        register("Pregnant", (name, contact) -> new PregnantCustomer(name, contact));
    }

    public static void register(String type, CustomerMaker maker) {
        typeNames.add(type);
        makers.add(maker);
    }

    public static Customer create(String type, String customerName, String contact) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Customer type cannot be empty.");
        }
        String wanted = type.trim();
        for (int i = 0; i < typeNames.size(); i++) {
            if (typeNames.get(i).equalsIgnoreCase(wanted)) {
                return makers.get(i).make(customerName, contact);
            }
        }
        throw new IllegalArgumentException("Invalid customer type.");
    }
}
