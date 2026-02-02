package com.hostel.app;

import com.hostel.service.HostelService;
import java.util.Scanner;

public class HostelMain {
    private static HostelService hostelService;

    public static void main(String[] args) {
        hostelService = new HostelService();
        Scanner sc = new Scanner(System.in);
        System.out.println("--- Hostel Allocation Console ---");

        // ALLOCATE
        try {
            boolean r = hostelService.allocateStudent("R001","ST9999","Vinay Kumar");
            System.out.println(r ? "ALLOCATED" : "FAILED");
        } catch (Exception e) {
            // Any error (including ORA-00001) -> just show FAILED, no error text
            System.out.println("FAILED");
        }

        // VACATE
        try {
            boolean r = hostelService.vacateStudent(7001);  // or any id your teacher tests
            System.out.println(r ? "VACATED" : "FAILED");
        } catch (Exception e) {
            // Any error -> just show FAILED
            System.out.println("FAILED");
        }

        sc.close();
    }
}
