package tests;

import backend.*;
import java.util.ArrayList;
import java.util.List;

public class TestType {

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
    public static void main(String[] args) {
        String phone = "09102020159";

        Customer regular = new Customer("Minari", phone);
        Customer senior = new SeniorCustomer("Flor", phone);
        Customer pwd = new PwdCustomer("Cara", phone);
        Customer pregnant = new PregnantCustomer("Cherry", phone);

        show("Regular priority is 2", regular.getPriority() == 2);
        show("Senior priority is 1", senior.getPriority() == 1);
        show("PWD priority is 1", pwd.getPriority() == 1);
        show("Pregnant priority is 1", pregnant.getPriority() == 1);

        show("Regular type", regular.getCustomerType().equals("Regular"));
        show("Senior type", senior.getCustomerType().equals("Senior"));
        show("PWD type", pwd.getCustomerType().equals("PWD"));
        show("Pregnant type", pregnant.getCustomerType().equals("Pregnant"));

        show("Create Senior", CustomerFactory.create("Senior", "Eli", phone).getPriority() == 1);

        Staff staff = new Staff("Chae", "shoot");
        Admin admin = new Admin("admin@pharmacy.com", "admin123");

        show("Staff role", staff.getRole().equals("Staff"));
        show("Admin role", admin.getRole().equals("Admin"));
        show("Staff cannot manage staff", staff.canManageStaff() == false);
        show("Admin can manage staff", admin.canManageStaff() == true);

        List<WalkInQueue> queue = new ArrayList<>();
        WalkInQueue.registerWalkIn(queue, regular, "Paracetamol", "Biogesic", "500 mg", 1);
        WalkInQueue.registerWalkIn(queue, senior, "Paracetamol", "Biogesic", "500 mg", 1);
        List<WalkInQueue> arranged = WalkInQueue.arrangeQueue(queue);
        show("Senior is served first", arranged.get(0).getCustomerType().equals("Senior"));
        show("Regular is served second", arranged.get(1).getCustomerType().equals("Regular"));
    
        System.out.println();
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }
}
