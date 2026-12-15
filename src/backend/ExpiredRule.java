package backend;

import java.time.LocalDate;

public class ExpiredRule implements ReportRule {
    @Override
    public String getName() {
        return "Expired";
    }

    @Override
    public boolean matches(Medicine medicine) {
        if (medicine == null) {
            return false;
        }
        return medicine.getExpirationDate().isBefore(LocalDate.now());
    }
}
