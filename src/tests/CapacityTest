package tests;

import backend.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CapacityTest {
    static int passed = 0;
    static int failed = 0;

    static void show(String test, boolean result) {
        if (result) {
            passed++;
            System.out.println("PASS  " + test);
        } else {
            failed++;
            System.out.println("FAIL  " + test);
        }
    }

    static boolean refused(Customer customer, int hour, int minute, int quantity,
            AppointmentScheduler scheduler, Inventory inventory, LocalDate day) {
        try {
            customer.createAppointment("Paracetamol", "Biogesic", "500mg", quantity,
                    day, LocalTime.of(hour, minute), scheduler, inventory);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    static boolean openPastFails(AppointmentScheduler scheduler) {
        try {
            scheduler.openSlot(LocalDate.now().minusDays(1), LocalTime.of(9, 0));
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    static boolean completeFails(WalkInQueue entry, Inventory inventory) {
        try {
            entry.updateQueueStatus("Completed", inventory);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        String phone = "09171234567";
        LocalDate day = LocalDate.now().plusDays(2);
        Customer ana = new Customer("Ana", phone);

        Inventory inventory = new Inventory();
        inventory.addMedicine("Paracetamol", "Biogesic", "500mg", 1000, LocalDate.now().plusMonths(6));

        AppointmentScheduler scheduler = new AppointmentScheduler();
        for (int hour = 8; hour <= 16; hour++) {
            scheduler.openSlot(day, LocalTime.of(hour, 0));
            scheduler.openSlot(day, LocalTime.of(hour, 30));
            scheduler.openSlot(day, LocalTime.of(hour, 45));
        }

        show("1st booking at 8:00 is accepted", !refused(ana, 8, 0, 1, scheduler, inventory, day));
        show("2nd booking at 8:00 is accepted", !refused(ana, 8, 30, 1, scheduler, inventory, day));
        show("3rd booking at 8:00 is refused (hour full)", refused(ana, 8, 45, 1, scheduler, inventory, day));

        for (int hour = 9; hour <= 15; hour++) {
            refused(ana, hour, 0, 1, scheduler, inventory, day);
            refused(ana, hour, 30, 1, scheduler, inventory, day);
        }
        show("Day has 16 appointments", scheduler.getAppointmentList().size() == 16);
        show("17th booking is refused (day full)", refused(ana, 16, 0, 1, scheduler, inventory, day));


        show("Slot that was never opened is refused", refused(ana, 6, 0, 1, scheduler, inventory, day));
        show("Zero quantity is refused", refused(ana, 16, 30, 0, scheduler, inventory, day));
        show("More than the stock is refused", refused(ana, 16, 30, 5000, scheduler, inventory, day));
        show("Past date cannot be opened", openPastFails(scheduler));
        show("Calendar hides full hour", !scheduler.checkAvailableTime(day, LocalTime.of(8, 45)));

        
        Customer regular = new Customer("Minari", phone);
        Customer senior = CustomerFactory.create("Senior", "Flor", phone);
        Customer pwd = CustomerFactory.create("PWD", "Dina", phone);
        List<WalkInQueue> queue = new ArrayList<>();
        show("Empty queue arranges to empty list", WalkInQueue.arrangeQueue(queue).size() == 0);

        WalkInQueue r1 = WalkInQueue.registerWalkIn(queue, regular, "Paracetamol", "Biogesic", "500mg", 1);
        WalkInQueue s1 = WalkInQueue.registerWalkIn(queue, senior, "Paracetamol", "Biogesic", "500mg", 1);
        WalkInQueue p1 = WalkInQueue.registerWalkIn(queue, pwd, "Paracetamol", "Biogesic", "500mg", 1);
        WalkInQueue r2 = WalkInQueue.registerWalkIn(queue, regular, "Paracetamol", "Biogesic", "500mg", 1);

        List<WalkInQueue> order = WalkInQueue.arrangeQueue(queue);
        show("Queue numbers go 1, 2, 3, 4", r1.getQueueNumber() == 1 && r2.getQueueNumber() == 4);
        show("1st served is Senior (priority, earliest)", order.get(0) == s1);
        show("2nd served is PWD (same priority, later number)", order.get(1) == p1);
        show("3rd served is first Regular", order.get(2) == r1);
        show("4th served is second Regular", order.get(3) == r2);

        s1.updateQueueStatus("Completed", inventory);
        show("Completed entry leaves the waiting list", WalkInQueue.arrangeQueue(queue).size() == 3);
        show("Next served is now PWD", WalkInQueue.arrangeQueue(queue).get(0) == p1);
        show("Completing twice is refused", completeFails(s1, inventory));

        System.out.println();
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }
}
