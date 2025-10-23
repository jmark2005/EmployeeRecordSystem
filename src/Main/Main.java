package main;

import config.config;
import java.util.*;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final config db = new config();
    
    // View all users (for admin)
    public static void viewUsers() {
        String query = "SELECT * FROM tbl_user";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] columns = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        db.viewRecords(query, headers, columns);
    }
    
    // View all employees
    public static void viewEmployees() {
        String query = "SELECT * FROM tbl_employee";
        String[] headers = {"ID", "Name", "Department ID", "Date Hired"};
        String[] columns = {"employee_id", "e_name", "department_id", "date_hired"};
        db.viewRecords(query, headers, columns);
    }
    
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

    private static void registerUser() {
        System.out.println("\n=== REGISTER USER ===");

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        // Check if email already exists
        while (!db.fetchRecords("SELECT * FROM tbl_user WHERE u_email = ?", email).isEmpty()) {
            System.out.print("Email already exists, Enter another Email: ");
            email = sc.nextLine();
        }

        System.out.print("Enter Type (1 - Admin / 2 - Client / 3 - Organizer): ");
        int type = sc.nextInt();
        sc.nextLine();
        String tp = type == 1 ? "Admin" : type == 2 ? "Client" : "Organizer";

        System.out.print("Enter Password: ");
        String pass = sc.nextLine();

        db.addRecord(
                "INSERT INTO tbl_user(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)",
                name, email, tp, "Pending", pass);

        System.out.println("Registration successful! Waiting for Admin approval.");
    }
    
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

        if (stat.equalsIgnoreCase("Pending")) {
            System.out.println("Account is Pending. Contact the Admin!");
            return;
        }
        
        System.out.println("LOGIN SUCCESS!");
        if (type.equalsIgnoreCase("Admin")) {
            adminDashboard();
        } else if (type.equalsIgnoreCase("Client")) {
            clientDashboard();
        } else if (type.equalsIgnoreCase("Organizer")) {
            organizerDashboard();
        }
    }
    
    // --- Admin dashboard ---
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
            System.out.println("[0] Logout");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    viewUsers();
                    break;
                case 2:
                    viewUsers();
                    System.out.print("Enter ID to Approve (0 to cancel): ");
                    int approveId = sc.nextInt();
                    sc.nextLine();
                    if (approveId != 0) {
                        db.updateRecord("UPDATE tbl_user SET u_status =? WHERE u_id =?", "Approved", approveId);
                        System.out.println("Account Approved!");
                    }
                    break;
                case 3:
                    viewUsers();
                    System.out.print("Enter ID to update (0 to cancel): ");
                    int updateId = sc.nextInt();
                    sc.nextLine();
                    if (updateId != 0) updateUser(updateId);
                    break;
                case 4:
                    viewUsers();
                    System.out.print("Enter ID to delete (0 to cancel): ");
                    int deleteId = sc.nextInt();
                    sc.nextLine();
                    if (deleteId != 0) deleteUser(deleteId);
                    break;
                case 5:
                    registerUserAdmin();
                    break;
                case 6:
                    manageEmployees();
                    break;
                case 0:
                    System.out.println("Logging out...");
                    stay = false;
                    break;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }
    
    private static void registerUserAdmin() {
        System.out.println("\n=== ADD NEW USER ===");

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        while (!db.fetchRecords("SELECT * FROM tbl_user WHERE u_email = ?", email).isEmpty()) {
            System.out.print("Email already exists, enter another: ");
            email = sc.nextLine();
        }
        
        System.out.print("Enter Type (1-Admin, 2-Client, 3-Organizer): ");
        int type = sc.nextInt();
        sc.nextLine();
        String tp = type == 1 ? "Admin" : type == 2 ? "Client" : "Organizer";

        System.out.print("Enter Password: ");
        String pass = sc.nextLine();

        db.addRecord(
                "INSERT INTO tbl_user(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)",
                name, email, tp, "Pending", pass);

        System.out.println("User added successfully!");
    }
    
    private static void updateUser(int id) {
        System.out.print("Enter new Name: ");
        String name = sc.nextLine();

        System.out.print("Enter new Type (1-Admin, 2-Client, 3-Organizer): ");
        int type = sc.nextInt();
        sc.nextLine();
        String tp = type == 1 ? "Admin" : type == 2 ? "Client" : "Organizer";

        db.updateRecord("UPDATE tbl_user SET u_name = ?, u_type = ? WHERE u_id = ?", name, tp, id);
        System.out.println("User updated!");
    }
    
    private static void deleteUser(int id) {
        List<Map<String, Object>> res = db.fetchRecords("SELECT u_status FROM tbl_user WHERE u_id = ?", id);
        if (!res.isEmpty() && res.get(0).get("u_status").toString().equalsIgnoreCase("Approved")) {
            System.out.println("Cannot delete an Approved account!");
            return;
        }
        db.updateRecord("DELETE FROM tbl_user WHERE u_id =?", id);
        System.out.println("User deleted!");
    }
    
    // --- Employee Management (for Admin) ---
    private static void manageEmployees() {
        boolean stay = true;
        while (stay) {
            System.out.println("\n=== EMPLOYEE MANAGEMENT ===");
            System.out.println("[1] Add Employee");
            System.out.println("[2] View Employees");
            System.out.println("[3] Update Employee");
            System.out.println("[4] Delete Employee");
            System.out.println("[0] Back to Admin Dashboard");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    addEmployee();
                    break;
                case 2:
                    viewEmployees();
                    break;
                case 3:
                    viewEmployees();
                    System.out.print("Enter Employee ID to Update: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    updateEmployee(id);
                    break;
                case 4:
                    viewEmployees();
                    System.out.print("Enter Employee ID to Delete: ");
                    int delId = sc.nextInt();
                    sc.nextLine();
                    deleteEmployee(delId);
                    break;
                case 0:
                    stay = false;
                    break;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }
    
    private static void addEmployee() {
        System.out.print("Enter employee ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter employee name: ");
        String name = sc.nextLine();

        System.out.print("Enter department ID: ");
        int dept = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Date Hired (YYYY-MM-DD): ");
        String dhired = sc.nextLine();

        String sqlInsert = "INSERT INTO tbl_employee(employee_id, e_name, department_id, date_hired) VALUES (?, ?, ?, ?)";
        db.addRecord(sqlInsert, id, name, dept, dhired);
        System.out.println("Employee added successfully!");
    }
    
    private static void updateEmployee(int id) {
        System.out.print("Enter new name: ");
        String name = sc.nextLine();

        System.out.print("Enter new department ID: ");
        int dept = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter new date hired (YYYY-MM-DD): ");
        String dhired = sc.nextLine();

        String qry = "UPDATE tbl_employee SET e_name = ?, department_id = ?, date_hired = ? WHERE employee_id = ?";
        db.updateRecord(qry, name, dept, dhired, id);
        System.out.println("Employee updated!");
    }

    private static void deleteEmployee(int id) {
        db.updateRecord("DELETE FROM tbl_employee WHERE employee_id = ?", id);
        System.out.println("Employee deleted!");
    }
    
    // --- Client dashboard ---
    private static void clientDashboard() {
        boolean stay = true;
        while (stay) {
            System.out.println("\n=== CLIENT DASHBOARD ===");
            System.out.println("[1] View Profile");
            System.out.println("[0] Logout");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("Client Profile here...");
                    System.out.print("\nDo you want to stay in Client Dashboard? (Y/N): ");
                    String cont = sc.nextLine();
                    if (cont.equalsIgnoreCase("N")) stay = false;
                    break;
                case 0:
                    System.out.println("Logging out...");
                    stay = false;
                    break;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }
    
    // --- Organizer dashboard ---
    private static void organizerDashboard() {
        boolean stay = true;
        while (stay) {
            System.out.println("\n=== ORGANIZER DASHBOARD ===");
            System.out.println("[1] Manage Events");
            System.out.println("[0] Logout");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("Organizer event management here...");
                    System.out.print("\nDo you want to stay in Organizer Dashboard? (Y/N): ");
                    String cont = sc.nextLine();
                    if (cont.equalsIgnoreCase("N")) stay = false;
                    break;
                case 0:
                    System.out.println("Logging out...");
                    stay = false;
                    break;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }
}