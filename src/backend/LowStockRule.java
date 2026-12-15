package backend;

public class LowStockRule implements ReportRule {
    @Override
    public String getName() {
        return "Low stock";
    }

    @Override
    public boolean matches(Medicine medicine) {
        if (medicine == null) {
            return false;
        }
        return medicine.getQuantity() < 51;
    }
}
