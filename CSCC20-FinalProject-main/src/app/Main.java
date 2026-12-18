package app;

import dao.PersonnelDAO;
import database.DatabaseConnection;
import database.DatabaseInitializer;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;
import models.Employee;
import models.Personnel;

/**
 * Main entry point for the Human Resource Information System (HRIS).
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            DatabaseInitializer.initialize(conn);
        } catch (SQLException e) {
            System.out.println("Failed to initialize database: " + e.getMessage());
            return;
        }

        Scanner sc = Employee.getScanner();
        PersonnelDAO dao = new PersonnelDAO();

        while (true) {
            System.out.println("\n=== HRIS Menu ===");
            System.out.println("1. Add Employee");
            System.out.println("2. Edit Employee");
            System.out.println("3. Remove Employee");
            System.out.println("4. View All Employees");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            if (!sc.hasNextLine()) {
                break;
            }
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    Employee.addEmployee();
                    break;
                case "2":
                    Employee.editEmployee();
                    break;
                case "3":
                    Employee.removeEmployee();
                    break;
                case "4":
                    try {
                        Personnel[] list = dao.getAll();
                        if (list.length == 0) {
                            System.out.println("No employees found.");
                        } else {
                            for (Personnel p : list) {
                                System.out.println("ID: " + p.getId()
                                        + " | " + p.getEmployeeNumber()
                                        + " | " + p.getFullName()
                                        + " | Birth Date: " + p.getBirthDate()
                                        + " (Age: " + p.calculateAge() + ")"
                                        + " | " + p.getPosition() + " - " + p.getDepartment());
                            }
                        }
                    } catch (SQLException e) {
                        System.out.println("Failed to load employees: " + e.getMessage());
                    }
                    break;
                case "5":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Please choose 1-5.");
            }
        }
    }
}
