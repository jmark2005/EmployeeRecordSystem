package config;

import java.sql.*;
import java.util.*;

public class config {
    private static Connection con;

    // ================================
    // CONNECT TO DB
    // ================================
    public static Connection connectDB() {
        try {
            if (con == null || con.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                con = DriverManager.getConnection("jdbc:sqlite:employeedb.db");
                System.out.println("Database connected!");

                Statement stmt = con.createStatement();

                // --- tbl_user ---
                String sqlUser = "CREATE TABLE IF NOT EXISTS tbl_user ("
                        + "u_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "u_name TEXT NOT NULL, "
                        + "u_email TEXT UNIQUE NOT NULL, "
                        + "u_type TEXT NOT NULL, "
                        + "u_status TEXT NOT NULL, "
                        + "u_pass TEXT NOT NULL"
                        + ");";
                stmt.execute(sqlUser);

                // --- tbl_employee ---
                String sqlEmployee = "CREATE TABLE IF NOT EXISTS tbl_employee ("
                        + "employee_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "e_name TEXT NOT NULL, "
                        + "department_id INTEGER, "
                        + "date_hired DATE, "
                        + "FOREIGN KEY(department_id) REFERENCES tbl_department(department_id)"
                        + ");";
                stmt.execute(sqlEmployee);

                // --- tbl_department ---
                String sqlDepartment = "CREATE TABLE IF NOT EXISTS tbl_department ("
                        + "department_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "department_name TEXT NOT NULL, "
                        + "description TEXT"
                        + ");";
                stmt.execute(sqlDepartment);

                // --- tbl_attendance ---
                String sqlAttendance = "CREATE TABLE IF NOT EXISTS tbl_attendance ("
                        + "attendance_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "emp_id INTEGER NOT NULL, "
                        + "date DATE NOT NULL, "
                        + "time_in TIME, "
                        + "time_out TIME, "
                        + "FOREIGN KEY(emp_id) REFERENCES tbl_employee(employee_id)"
                        + ");";
                stmt.execute(sqlAttendance);

                // --- tbl_salary ---
                String sqlSalary = "CREATE TABLE IF NOT EXISTS tbl_salary ("
                        + "emp_id INTEGER PRIMARY KEY, "
                        + "base_salary REAL, "
                        + "allowance REAL, "
                        + "deductions REAL, "
                        + "total_salary REAL, "
                        + "FOREIGN KEY(emp_id) REFERENCES tbl_employee(employee_id)"
                        + ");";
                stmt.execute(sqlSalary);

                stmt.close();
            }
        } catch (Exception e) {
            System.out.println("Connection Error: " + e.getMessage());
        }
        return con;
    }

    // ================================
    // ADD RECORD (INSERT)
    // ================================
    public void addRecord(String sql, Object... values) {
        try (PreparedStatement pstmt = connectDB().prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                pstmt.setObject(i + 1, values[i]);
            }
            pstmt.executeUpdate();
            System.out.println("Record added successfully!");
        } catch (Exception e) {
            System.out.println("Add Error: " + e.getMessage());
        }
    }

    // ================================
    // UPDATE RECORD
    // ================================
    public void updateRecord(String sql, Object... values) {
        try (PreparedStatement pstmt = connectDB().prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                pstmt.setObject(i + 1, values[i]);
            }
            pstmt.executeUpdate();
            System.out.println("Record updated successfully!");
        } catch (Exception e) {
            System.out.println("Update Error: " + e.getMessage());
        }
    }

    // ================================
    // VIEW RECORDS (for Admin)
    // ================================
    public void viewRecords(String sqlQuery, String[] columnHeaders, String[] columnNames) {
        if (columnHeaders.length != columnNames.length) {
            System.out.println("Error: Mismatch between column headers and column names.");
            return;
        }

        try (Connection conn = this.connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sqlQuery);
             ResultSet rs = pstmt.executeQuery()) {

            // Print headers
            StringBuilder headerLine = new StringBuilder();
            headerLine.append("--------------------------------------------------------------------------------\n| ");
            for (String header : columnHeaders) {
                headerLine.append(String.format("%-20s | ", header));
            }
            headerLine.append("\n--------------------------------------------------------------------------------");
            System.out.println(headerLine);

            // Print rows
            while (rs.next()) {
                StringBuilder row = new StringBuilder("| ");
                for (String colName : columnNames) {
                    String value = rs.getString(colName);
                    row.append(String.format("%-20s | ", value != null ? value : ""));
                }
                System.out.println(row);
            }

            System.out.println("--------------------------------------------------------------------------------");

        } catch (SQLException e) {
            System.out.println("Error retrieving records: " + e.getMessage());
        }
    }

    // ================================
    // FETCH RECORDS (for login/checking)
    // ================================
    public List<Map<String, Object>> fetchRecords(String sql, Object... values) {
        List<Map<String, Object>> list = new ArrayList<>();
        try (PreparedStatement pstmt = connectDB().prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                pstmt.setObject(i + 1, values[i]);
            }
            ResultSet rs = pstmt.executeQuery();
            ResultSetMetaData md = rs.getMetaData();
            int columns = md.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>(columns);
                for (int i = 1; i <= columns; i++) {
                    row.put(md.getColumnName(i), rs.getObject(i));
                }
                list.add(row);
            }
        } catch (Exception e) {
            System.out.println("Fetch Error: " + e.getMessage());
        }
        return list;
    }

    // ================================
    // DELETE RECORD
    // ================================
    public void deleteRecord(String sql, Object... values) {
        try (PreparedStatement pstmt = connectDB().prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                pstmt.setObject(i + 1, values[i]);
            }
            pstmt.executeUpdate();
            System.out.println("Record deleted successfully!");
        } catch (Exception e) {
            System.out.println("Delete Error: " + e.getMessage());
        }
    }
}
