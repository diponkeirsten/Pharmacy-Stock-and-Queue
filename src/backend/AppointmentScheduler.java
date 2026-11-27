package backend;

public class AppointmentScheduler {
    private int maxAppointmentPerDay = 16;
    private int maxAppointmentPerHour = 2;

    public AppointmentScheduler() {
    }

    public int getMaxAppointmentPerDay() {
        return maxAppointmentPerDay;
    }

    public int getMaxAppointmentPerHour() {
        return maxAppointmentPerHour;
    }
}