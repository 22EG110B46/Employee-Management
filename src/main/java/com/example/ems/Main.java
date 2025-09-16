package com.example.ems;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        EmployeeDAO dao = new EmployeeDAO();
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n=== Employee Management ===");
            System.out.println("1. Add Employee");
            System.out.println("2. View Employees");
            System.out.println("3. Delete Employee");
            System.out.println("4. Update Employee");
            System.out.println("5. Search by ID");
            System.out.println("6. Search by Name");
            System.out.println("7. Search by Department");
            System.out.println("8. View Sorted");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1: dao.addEmployee(); break;
                case 2: dao.viewEmployees(); break;
                case 3: dao.deleteEmployee(); break;
                case 4: dao.updateEmployee(); break;
                case 5: dao.searchById(); break;
                case 6: dao.searchByName(); break;
                case 7: dao.searchByDepartment(); break;
                case 8: dao.viewEmployeesSortedMenu(); break;
                case 9: System.out.println("Bye."); break;
                default: System.out.println("Invalid choice.");
            }
        } while (choice != 9);

        sc.close();
    }
}
