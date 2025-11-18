package main;

import config.config;
import java.util.*;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final config db = new config();

    // ================================
    // VIEW USERS
    // ================================
    public static void viewUsers() {
        String query = "SELECT * FROM tbl_user";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] columns = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        db.viewRecords(query, headers, columns);
    }

    // ================================
    // VIEW EMPLOYEES
    // ================================
    public static void viewEmployees() {
        String query = "SELECT * FROM tbl_employee";
        String[] headers = {"ID", "Name", "Department ID", "Date Hired"};
        String[] columns = {"employee_id", "e_name", "department_id", "date_hired"};
        db.viewRecords(query, headers, columns);
    }

    // ================================
    // MAIN
    // ================================
    public static void main(String[] args) {
        db.connectDB();
        boolean running = true;

        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("[1] Login");
            System.out.println("[2] Register");
            System.out.println("[0] Exit");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    loginUser();
                    break;
                case 2:
                    registerUser();
                    break;
                case 0:
                    running = false;
                    System.out.println("Thank you! Program Ended.");
                    break;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }

    // ================================
    // REGISTER USER
    // ================================
    private static void registerUser() {
        System.out.println("\n=== REGISTER USER ===");

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        while (!db.fetchRecords("SELECT * FROM tbl_user WHERE u_email = ?", email).isEmpty()) {
            System.out.print("Email already exists, Enter another Email: ");
            email = sc.nextLine();
        }

        System.out.print("Enter Type (1 - Admin / 2 - Employee): ");
        int type = sc.nextInt();
        sc.nextLine();

        String tp = (type == 1) ? "Admin" : "Employee";

        System.out.print("Enter Password: ");
        String pass = sc.nextLine();

        db.addRecord(
                "INSERT INTO tbl_user(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)",
                name, email, tp, "Pending", pass);

        System.out.println("Registration successful! Waiting for Admin approval.");
    }

    // ================================
    // LOGIN USER
    // ================================
    private static void loginUser() {
        System.out.println("\n=== LOGIN ===");
        System.out.print("Enter Email: ");
        String email = sc.nextLine();
        System.out.print("Enter Password: ");
        String pass = sc.nextLine();

        List<Map<String, Object>> result = db.fetchRecords(
                "SELECT * FROM tbl_user WHERE u_email =? AND u_pass =?", email, pass);

        if (result.isEmpty()) {
            System.out.println("INVALID CREDENTIALS");
            return;
        }

        Map<String, Object> user = result.get(0);
        String stat = user.get("u_status").toString();
        String type = user.get("u_type").toString();
        int userId = Integer.parseInt(user.get("u_id").toString());

        if (stat.equalsIgnoreCase("Pending")) {
            System.out.println("Account is Pending. Contact the Admin!");
            return;
        }

        System.out.println("LOGIN SUCCESS!");

        if (type.equalsIgnoreCase("Admin")) {
            adminDashboard();
        } else if (type.equalsIgnoreCase("Employee")) {
            employeeDashboard(userId);
        }
    }

    // ================================
    // ADMIN DASHBOARD
    // ================================
    private static void adminDashboard() {
        boolean stay = true;

        while (stay) {
            System.out.println("\n=== ADMIN DASHBOARD ===");
            System.out.println("[1] View Users");
            System.out.println("[2] Approve Account");
            System.out.println("[3] Update User");
            System.out.println("[4] Delete User");
            System.out.println("[5] Add User");
            System.out.println("[6] Manage Employees");
            System.out.println("[7] Manage Departments");
            System.out.println("[8] View Attendance Records");
            System.out.println("[9] Manage Salaries");
            System.out.println("[0] Logout");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    viewUsers();
                    break;
                case 7:
                    manageDepartments();
                    break;
                case 8:
                    viewAttendanceAdmin();
                    break;
                case 9:
                    manageSalaries();
                    break;
                case 0:
                    stay = false;
                    break;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }

    // ================================
    // EMPLOYEE DASHBOARD
    // ================================
    private static void employeeDashboard(int empId) {
        boolean loop = true;

        while (loop) {
            System.out.println("\n=== EMPLOYEE DASHBOARD ===");
            System.out.println("[1] Time In");
            System.out.println("[2] Time Out");
            System.out.println("[3] View My Attendance");
            System.out.println("[0] Logout");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    timeIn(empId);
                    break;
                case 2:
                    timeOut(empId);
                    break;
                case 3:
                    viewMyAttendance(empId);
                    break;
                case 0:
                    loop = false;
                    break;
                default:
                    System.out.println("Invalid!");
            }
        }
    }

    // ================================
    // DEPARTMENT MANAGEMENT
    // ================================
    private static void manageDepartments() {
        boolean loop = true;

        while (loop) {
            System.out.println("\n=== DEPARTMENT MANAGEMENT ===");
            System.out.println("[1] View Departments");
            System.out.println("[2] Add Department");
            System.out.println("[3] Edit Department");
            System.out.println("[4] Delete Department");
            System.out.println("[0] Back");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    viewDepartments();
                    break;
                case 2:
                    addDepartment();
                    break;
                case 3:
                    editDepartment();
                    break;
                case 4:
                    deleteDepartment();
                    break;
                case 0:
                    loop = false;
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void viewDepartments() {
        String query = "SELECT * FROM tbl_department";
        String[] headers = {"ID", "Department Name", "Description"};
        String[] columns = {"department_id", "department_name", "description"};
        db.viewRecords(query, headers, columns);
    }

    private static void addDepartment() {
        System.out.print("Enter Department Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Description: ");
        String desc = sc.nextLine();

        db.addRecord("INSERT INTO tbl_department(department_name, description) VALUES (?, ?)", name, desc);
        System.out.println("Department Added!");
    }

    private static void editDepartment() {
        viewDepartments();
        System.out.print("Enter Department ID to Edit: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter New Name: ");
        String newName = sc.nextLine();
        System.out.print("Enter New Description: ");
        String newDesc = sc.nextLine();

        db.updateRecord("UPDATE tbl_department SET department_name=?, description=? WHERE department_id=?",
                newName, newDesc, id);

        System.out.println("Department Updated!");
    }

    private static void deleteDepartment() {
        viewDepartments();
        System.out.print("Enter Department ID to Delete: ");
        int id = sc.nextInt();
        sc.nextLine();

        db.deleteRecord("DELETE FROM tbl_department WHERE department_id=?", id);
        System.out.println("Deleted!");
    }

    // ================================
    // ATTENDANCE SYSTEM
    // ================================
    private static void timeIn(int empId) {
        db.addRecord("INSERT INTO tbl_attendance(emp_id, date, time_in) VALUES (?, DATE('now'), TIME('now'))", empId);
        System.out.println("Successfully TIME-IN recorded!");
    }

    private static void timeOut(int empId) {
        db.updateRecord("UPDATE tbl_attendance SET time_out = TIME('now') WHERE emp_id=? AND date=DATE('now')", empId);
        System.out.println("TIME-OUT recorded!");
    }

    private static void viewMyAttendance(int empId) {
        String query = "SELECT * FROM tbl_attendance WHERE emp_id=" + empId;
        String[] headers = {"Employee ID", "Date", "Time In", "Time Out"};
        String[] columns = {"emp_id", "date", "time_in", "time_out"};
        db.viewRecords(query, headers, columns);
    }

    private static void viewAttendanceAdmin() {
        String query = "SELECT * FROM tbl_attendance";
        String[] headers = {"Emp ID", "Date", "Time In", "Time Out"};
        String[] columns = {"emp_id", "date", "time_in", "time_out"};
        db.viewRecords(query, headers, columns);
    }

    // ================================
    // SALARY SYSTEM
    // ================================
    private static void manageSalaries() {
        boolean loop = true;

        while (loop) {
            System.out.println("\n=== SALARY MANAGEMENT ===");
            System.out.println("[1] View Salary Records");
            System.out.println("[2] Update Salary");
            System.out.println("[0] Back");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    viewSalaries();
                    break;
                case 2:
                    updateSalary();
                    break;
                case 0:
                    loop = false;
                    break;
                default:
                    System.out.println("Invalid!");
            }
        }
    }

    private static void viewSalaries() {
        String query = "SELECT * FROM tbl_salary";
        String[] headers = {"Emp ID", "Base", "Allowance", "Deductions", "Total"};
        String[] cols = {"emp_id", "base_salary", "allowance", "deductions", "total_salary"};
        db.viewRecords(query, headers, cols);
    }

    private static void updateSalary() {
        viewEmployees();
        System.out.print("Enter Employee ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Base Salary: ");
        double base = sc.nextDouble();
        System.out.print("Enter Allowance: ");
        double allowance = sc.nextDouble();
        System.out.print("Enter Deductions: ");
        double ded = sc.nextDouble();

        double total = base + allowance - ded;

        db.updateRecord(
                "REPLACE INTO tbl_salary(emp_id, base_salary, allowance, deductions, total_salary) VALUES (?, ?, ?, ?, ?)",
                id, base, allowance, ded, total);

        System.out.println("Salary Updated!");
    }
}
