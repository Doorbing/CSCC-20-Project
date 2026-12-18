package models;

import dao.PersonnelDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Employee Class (Subclass of Personnel).
 * This class provides console-based CRUD operations for managing employee records.
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class Employee extends Personnel {

    /** Shared scanner for console input (never closed mid-program to avoid closing System.in). */
    private static final Scanner sc = new Scanner(System.in);

    /**
     * Returns the shared console Scanner used by Employee CRUD methods.
     *
     * @return the shared Scanner bound to System.in
     */
    public static Scanner getScanner() {
        return sc;
    }

    /**
     * Creates an Employee object.
     *
     * @param firstName (String, required) the employee's first name
     * @param lastName (String, required) the employee's last name
     * @param middleName (String, optional) the employee's middle name
     * @param suffix (String, optional) the name suffix
     * @param prefix (String, optional) the name prefix
     * @param sex (String, required) the biological sex
     * @param birthDate (LocalDate, required) the birth date
     * @param civilStatus (String, required) the civil status
     * @param email (String, optional) the email address
     * @param primaryContactNumber (String, required) the primary contact number
     * @param secondaryContactNumber (String, optional) the secondary contact number
     * @param address1 (String, required) the primary address
     * @param address2 (String, optional) the secondary address
     * @param cityMunicipality (String, required) the city or municipality
     * @param employeeNumber (String, required) the employee number
     * @param position (String, required) the employee's position
     * @param department (String, required) the employee's department
     * @param hireDate (LocalDate, required) the employee's hire date
     * @param employmentStatus (String, required) the employment status
     * @param sssNumber (String, optional) the SSS number
     * @param tinNumber (String, optional) the TIN number
     * @param philHealthNumber (String, optional) the PhilHealth number
     * @param pagibigNumber (String, optional) the Pag-IBIG number
     * @param governmentIdNumber (String, optional) the government ID number
     * @param emergencyContactName (String, optional) the emergency contact name
     * @param emergencyContactRelationship (String, optional) the emergency contact relationship
     * @param emergencyContactNumber (String, optional) the emergency contact number
     * @param isActive (boolean) indicates whether the employee is active
     * @param lastActiveDate (LocalDate, optional) the last active date
     * @param notes (String, optional) additional notes
     */
    public Employee(
        String firstName,
        String lastName,
        String middleName,
        String suffix,
        String prefix,
        String sex,
        LocalDate birthDate,
        String civilStatus,
        String email,
        String primaryContactNumber,
        String secondaryContactNumber,
        String address1,
        String address2,
        String cityMunicipality,
        String employeeNumber,
        String position,
        String department,
        LocalDate hireDate,
        String employmentStatus,
        String sssNumber,
        String tinNumber,
        String philHealthNumber,
        String pagibigNumber,
        String governmentIdNumber,
        String emergencyContactName,
        String emergencyContactRelationship,
        String emergencyContactNumber,
        boolean isActive,
        LocalDate lastActiveDate,
        String notes
    ) {
        super(
            firstName,
            lastName,
            middleName,
            suffix,
            prefix,
            sex,
            birthDate,
            civilStatus,
            email,
            primaryContactNumber,
            secondaryContactNumber,
            address1,
            address2,
            cityMunicipality,
            employeeNumber,
            position,
            department,
            hireDate,
            employmentStatus,
            sssNumber,
            tinNumber,
            philHealthNumber,
            pagibigNumber,
            governmentIdNumber,
            emergencyContactName,
            emergencyContactRelationship,
            emergencyContactNumber,
            isActive,
            lastActiveDate,
            notes
        );
    }

    private static String readRequiredString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This field is required. Please enter a value.");
        }
    }

    private static String readOptionalString(String prompt) {
        System.out.print(prompt);
        String input = sc.nextLine().trim();
        return input.isEmpty() ? null : input;
    }

    private static LocalDate readRequiredDate(String prompt, boolean rejectFuture, LocalDate notBefore) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("This date is required. Please use YYYY-MM-DD format.");
                continue;
            }
            try {
                LocalDate parsed = LocalDate.parse(input);
                if (rejectFuture && parsed.isAfter(LocalDate.now())) {
                    System.out.println("Date cannot be in the future. Please try again.");
                    continue;
                }
                if (notBefore != null && parsed.isBefore(notBefore)) {
                    System.out.println("Date cannot be earlier than " + notBefore + ". Please try again.");
                    continue;
                }
                return parsed;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please enter the date as YYYY-MM-DD.");
            }
        }
    }

    private static LocalDate readOptionalDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please enter YYYY-MM-DD or leave blank.");
            }
        }
    }

    private static LocalDate readDateUpdate(String prompt, LocalDate current, boolean rejectFuture, LocalDate notBefore) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) {
                return current;
            }
            try {
                LocalDate parsed = LocalDate.parse(input);
                if (rejectFuture && parsed.isAfter(LocalDate.now())) {
                    System.out.println("Date cannot be in the future. Please try again.");
                    continue;
                }
                if (notBefore != null && parsed.isBefore(notBefore)) {
                    System.out.println("Date cannot be earlier than " + notBefore + ". Please try again.");
                    continue;
                }
                return parsed;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please enter YYYY-MM-DD or leave blank to keep current.");
            }
        }
    }

    private static Boolean parseYesNo(String input) {
        String normalized = input.trim().toLowerCase();
        if (normalized.equals("true") || normalized.equals("yes") || normalized.equals("y") || normalized.equals("1")) {
            return Boolean.TRUE;
        }
        if (normalized.equals("false") || normalized.equals("no") || normalized.equals("n") || normalized.equals("0")) {
            return Boolean.FALSE;
        }
        return null;
    }

    /**
     * Prompts the user for employee details and inserts a new record into the database.
     */
    public static void addEmployee() {
        String firstName = readRequiredString("First Name: ");
        String lastName = readRequiredString("Last Name: ");
        String middleName = readOptionalString("Middle Name (optional): ");
        String suffix = readOptionalString("Suffix (optional): ");
        String prefix = readOptionalString("Prefix (optional): ");
        String sex = readRequiredString("Sex: ");
        LocalDate birthDate = readRequiredDate("Birth Date (YYYY-MM-DD): ", true, LocalDate.of(1900, 1, 1));
        String civilStatus = readRequiredString("Civil Status: ");
        String email = readOptionalString("Email (optional): ");
        String primaryContactNumber = readRequiredString("Primary Contact Number: ");
        String secondaryContactNumber = readOptionalString("Secondary Contact Number (optional): ");
        String address1 = readRequiredString("Address 1: ");
        String address2 = readOptionalString("Address 2 (optional): ");
        String cityMunicipality = readRequiredString("City/Municipality: ");

        String employeeNumber = readRequiredString("Employee Number: ");
        String position = readRequiredString("Position: ");
        String department = readRequiredString("Department: ");
        LocalDate hireDate = readRequiredDate("Hire Date (YYYY-MM-DD): ", false, birthDate);
        String employmentStatus = readRequiredString("Employment Status: ");

        String sssNumber = readOptionalString("SSS Number (optional): ");
        String tinNumber = readOptionalString("TIN Number (optional): ");
        String philHealthNumber = readOptionalString("PhilHealth Number (optional): ");
        String pagibigNumber = readOptionalString("Pag-IBIG Number (optional): ");
        String governmentIdNumber = readOptionalString("Government ID Number (optional): ");

        String emergencyContactName = readOptionalString("Emergency Contact Name (optional): ");
        String emergencyContactRelationship = readOptionalString("Relationship with Emergency Contact (optional): ");
        String emergencyContactNumber = readOptionalString("Emergency Contact Number (optional): ");

        boolean isActive = true;
        while (true) {
            System.out.print("Is Active? (yes/no, default yes): ");
            String activeInput = sc.nextLine().trim();
            if (activeInput.isEmpty()) {
                isActive = true;
                break;
            }
            Boolean parsed = parseYesNo(activeInput);
            if (parsed != null) {
                isActive = parsed;
                break;
            }
            System.out.println("Please enter yes/no (or true/false).");
        }

        LocalDate lastActiveDate = readOptionalDate("Last Active Date (YYYY-MM-DD) (optional): ");
        String notes = readOptionalString("Notes (optional): ");

        Employee emp = new Employee(
            firstName,
            lastName,
            middleName,
            suffix,
            prefix,
            sex,
            birthDate,
            civilStatus,
            email,
            primaryContactNumber,
            secondaryContactNumber,
            address1,
            address2,
            cityMunicipality,
            employeeNumber,
            position,
            department,
            hireDate,
            employmentStatus,
            sssNumber,
            tinNumber,
            philHealthNumber,
            pagibigNumber,
            governmentIdNumber,
            emergencyContactName,
            emergencyContactRelationship,
            emergencyContactNumber,
            isActive,
            lastActiveDate,
            notes
        );

        PersonnelDAO dao = new PersonnelDAO();

        try {
            if (dao.insert(emp)) {
                System.out.println("Employee added successfully");
                System.out.println("ID: " + emp.getId());
            } else {
                System.out.println("Failed to add Employee");
            }
        } catch (SQLException e) {
            System.out.println("Failed to add Employee");
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Prompts the user for an employee ID and removes that employee from the database.
     */
    public static void removeEmployee() {
        System.out.print("Enter ID to delete: ");
        int del;
        try {
            del = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID. Please enter a whole number.");
            return;
        }

        PersonnelDAO dao = new PersonnelDAO();

        try {
            if (dao.delete(del)) {
                System.out.println("Employee removed successfully");
            } else {
                System.out.println("Failed to remove Employee (ID not found)");
            }
        } catch (SQLException e) {
            System.out.println("Failed to remove Employee");
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Prompts the user for an employee ID and updates any fields the user enters.
     */
    public static void editEmployee() {
        PersonnelDAO dao = new PersonnelDAO();

        try {
            System.out.print("Enter Employee ID to edit: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            Personnel emp = dao.getById(id);

            if (emp == null) {
                System.out.println("Employee not found.");
                return;
            }

            System.out.println("Leave blank to keep existing information.");
            String input;

            System.out.print("First Name (" + emp.getFirstName() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setFirstName(input);

            System.out.print("Last Name (" + emp.getLastName() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setLastName(input);

            System.out.print("Middle Name (" + emp.getMiddleName() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setMiddleName(input);

            System.out.print("Suffix (" + emp.getSuffix() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setSuffix(input);

            System.out.print("Prefix (" + emp.getPrefix() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setPrefix(input);

            System.out.print("Sex (" + emp.getSex() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setSex(input);

            emp.setBirthDate(readDateUpdate(
                "Birth Date (YYYY-MM-DD) (" + emp.getBirthDate() + "): ",
                emp.getBirthDate(),
                true,
                LocalDate.of(1900, 1, 1)
            ));

            System.out.print("Civil Status (" + emp.getCivilStatus() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setCivilStatus(input);

            System.out.print("Email (" + emp.getEmail() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setEmail(input);

            System.out.print("Primary Contact Number (" + emp.getPrimaryContactNumber() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setPrimaryContactNumber(input);

            System.out.print("Secondary Contact Number (" + emp.getSecondaryContactNumber() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setSecondaryContactNumber(input);

            System.out.print("Address 1 (" + emp.getAddress1() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setAddress1(input);

            System.out.print("Address 2 (" + emp.getAddress2() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setAddress2(input);

            System.out.print("City/Municipality (" + emp.getCityMunicipality() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setCityMunicipality(input);

            System.out.print("Employee Number (" + emp.getEmployeeNumber() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setEmployeeNumber(input);

            System.out.print("Position (" + emp.getPosition() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setPosition(input);

            System.out.print("Department (" + emp.getDepartment() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setDepartment(input);

            emp.setHireDate(readDateUpdate(
                "Hire Date (YYYY-MM-DD) (" + emp.getHireDate() + "): ",
                emp.getHireDate(),
                false,
                emp.getBirthDate()
            ));

            System.out.print("Employment Status (" + emp.getEmploymentStatus() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setEmploymentStatus(input);

            System.out.print("SSS Number (" + emp.getSssNumber() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setSssNumber(input);

            System.out.print("TIN Number (" + emp.getTinNumber() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setTinNumber(input);

            System.out.print("PhilHealth Number (" + emp.getPhilHealthNumber() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setPhilHealthNumber(input);

            System.out.print("Pag-IBIG Number (" + emp.getPagibigNumber() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setPagibigNumber(input);

            System.out.print("Government ID Number (" + emp.getGovernmentIdNumber() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setGovernmentIdNumber(input);

            System.out.print("Emergency Contact Name (" + emp.getEmergencyContactName() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setEmergencyContactName(input);

            System.out.print("Relationship with Emergency Contact (" + emp.getEmergencyContactRelationship() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setEmergencyContactRelationship(input);

            System.out.print("Emergency Contact Number (" + emp.getEmergencyContactNumber() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setEmergencyContactNumber(input);

            while (true) {
                System.out.print("Is Active (" + (emp.getIsActive() ? "yes" : "no") + ") (yes/no, leave blank to keep): ");
                input = sc.nextLine().trim();
                if (input.isEmpty()) {
                    break;
                }
                Boolean parsed = parseYesNo(input);
                if (parsed != null) {
                    emp.setIsActive(parsed);
                    break;
                }
                System.out.println("Please enter yes/no (or true/false), or leave blank.");
            }

            emp.setLastActiveDate(readDateUpdate(
                "Last Active Date (YYYY-MM-DD) (" + emp.getLastActiveDate() + "): ",
                emp.getLastActiveDate(),
                false,
                null
            ));

            System.out.print("Notes (" + emp.getNotes() + "): ");
            input = sc.nextLine().trim();
            if (!input.isEmpty()) emp.setNotes(input);

            if (dao.update(emp)) {
                System.out.println("Employee updated successfully");
                System.out.println("ID: " + emp.getId());
            } else {
                System.out.println("Failed to update Employee");
            }
        } catch (SQLException e) {
            System.out.println("Failed to update Employee");
            System.out.println("Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID. Please enter a whole number.");
        }
    }
}
