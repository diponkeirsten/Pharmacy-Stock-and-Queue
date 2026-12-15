package backend;

import java.time.LocalDate;

public class NearExpiryRule implements ReportRule {
    @Override
    public String getName() {
       return "Near expiration";
    }

    @Override
    public boolean matches(Medicine medicine) {
        if (medicine == null) {
            return false;
    }
        LocalDate today = LocalDate.now();
        LocalDate date = medicine.getExpirationDate();
        return !date.isBefore(today) && !date.isAfter(today.plusMonths(1));
        }
}
