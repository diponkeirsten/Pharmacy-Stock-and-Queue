package backend;

public class OverstockRule implements ReportRule {

    @Override
    public String getName() {
        return "Overstock";
    }

    @Override
    public boolean matches(Medicine medicine) {
        if (medicine == null) {
            return false;
    }
    return medicine.getQuantity() > 500;
    }
}
