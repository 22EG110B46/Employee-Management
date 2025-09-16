package com.example.ems;

import java.sql.*;
import java.util.*;

public class EmployeeDAO {
    private final Scanner sc = new Scanner(System.in);

    public void addEmployee() {
        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Department: ");
        String dept = sc.nextLine();
        System.out.print("Enter Salary: ");
        double salary = Double.parseDouble(sc.nextLine());

        String sql = "INSERT INTO employees (name, department, salary) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, dept);
            ps.setDouble(3, salary);
            ps.executeUpdate();
            System.out.println("✅ Employee added.");
        } catch (SQLException e) {
            System.err.println("Error adding employee: " + e.getMessage());
        }
    }

    public void viewEmployees() {
        String sql = "SELECT id, name, department, salary, created_at FROM employees ORDER BY id";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("ID | Name | Department | Salary | Created At");
            System.out.println("---------------------------------------------");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %.2f | %s%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("department"),
                        rs.getDouble("salary"),
                        rs.getTimestamp("created_at").toString()
                );
            }
        } catch (SQLException e) {
            System.err.println("Error reading employees: " + e.getMessage());
        }
    }

    public void viewEmployeesSorted(String column, boolean asc) {
        Set<String> allowed = new HashSet<>(Arrays.asList("id", "name", "department", "salary", "created_at"));
        if (!allowed.contains(column)) column = "id";
        String order = asc ? "ASC" : "DESC";
        String sql = "SELECT id, name, department, salary, created_at FROM employees ORDER BY " + column + " " + order;

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            printResultHeader();
            while (rs.next()) {
                printEmployeeRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error reading employees: " + e.getMessage());
        }
    }

    public void viewEmployeesSortedMenu() {
        System.out.println("Sort by (id/name/department/salary): ");
        String col = sc.nextLine().trim().toLowerCase();
        System.out.println("Order (asc/desc): ");
        String ord = sc.nextLine().trim().toLowerCase();
        boolean asc = !"desc".equals(ord);
        viewEmployeesSorted(col, asc);
    }

    public void searchById() {
        System.out.print("Enter Employee ID: ");
        int id = parseIntInput(sc.nextLine(), -1);
        if (id <= 0) {
            System.out.println("Invalid ID.");
            return;
        }
        String sql = "SELECT id, name, department, salary, created_at FROM employees WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    printResultHeader();
                    printEmployeeRow(rs);
                } else {
                    System.out.println("No employee found with ID " + id);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching by ID: " + e.getMessage());
        }
    }

    public void searchByName() {
        System.out.print("Enter name or part of name to search: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) { System.out.println("Search term empty."); return; }
        String sql = "SELECT id, name, department, salary, created_at FROM employees WHERE name LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                printResultHeader();
                boolean any = false;
                while (rs.next()) {
                    printEmployeeRow(rs);
                    any = true;
                }
                if (!any) System.out.println("No results found for '" + name + "'");
            }
        } catch (SQLException e) {
            System.err.println("Error searching by name: " + e.getMessage());
        }
    }

    public void searchByDepartment() {
        System.out.print("Enter department (or part) to search: ");
        String dept = sc.nextLine().trim();
        if (dept.isEmpty()) { System.out.println("Search term empty."); return; }
        String sql = "SELECT id, name, department, salary, created_at FROM employees WHERE department LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + dept + "%");
            try (ResultSet rs = ps.executeQuery()) {
                printResultHeader();
                boolean any = false;
                while (rs.next()) {
                    printEmployeeRow(rs);
                    any = true;
                }
                if (!any) System.out.println("No results found for department '" + dept + "'");
            }
        } catch (SQLException e) {
            System.err.println("Error searching by department: " + e.getMessage());
        }
    }

    public void deleteEmployee() {
        System.out.print("Enter Employee ID to delete: ");
        int id = Integer.parseInt(sc.nextLine());
        String sql = "DELETE FROM employees WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("✅ Employee deleted.");
            else System.out.println("No employee found with that ID.");
        } catch (SQLException e) {
            System.err.println("Error deleting employee: " + e.getMessage());
        }
    }

    // Optional: small update method you can add later
    public void updateEmployee() {
        System.out.print("Enter Employee ID to update: ");
        int id = parseIntInput(sc.nextLine(), -1);
        if (id <= 0) { System.out.println("Invalid ID."); return; }

        // fetch current values
        String selectSql = "SELECT name, department, salary FROM employees WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement sel = conn.prepareStatement(selectSql)) {
            sel.setInt(1, id);
            try (ResultSet rs = sel.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("No employee found with ID " + id);
                    return;
                }
                String curName = rs.getString("name");
                String curDept = rs.getString("department");
                double curSalary = rs.getDouble("salary");

                System.out.println("Press Enter to keep current value.");
                System.out.print("Name [" + curName + "]: ");
                String nameInput = sc.nextLine().trim();
                String newName = nameInput.isEmpty() ? curName : nameInput;

                // duplicate name check (exclude this id)
                if (!newName.equalsIgnoreCase(curName) && isDuplicateName(newName, id)) {
                    System.out.println("⚠️ Another employee with that name exists. Update aborted.");
                    return;
                }

                System.out.print("Department [" + curDept + "]: ");
                String deptInput = sc.nextLine().trim();
                String newDept = deptInput.isEmpty() ? curDept : deptInput;

                System.out.print("Salary [" + curSalary + "]: ");
                String salaryInput = sc.nextLine().trim();
                double newSalary = salaryInput.isEmpty() ? curSalary : parseDoubleOrDefault(salaryInput, -1);

                if (newSalary <= 0) {
                    System.out.println("Invalid salary. Update aborted.");
                    return;
                }

                String updateSql = "UPDATE employees SET name = ?, department = ?, salary = ? WHERE id = ?";
                try (PreparedStatement ups = conn.prepareStatement(updateSql)) {
                    ups.setString(1, newName);
                    ups.setString(2, newDept);
                    ups.setDouble(3, newSalary);
                    ups.setInt(4, id);
                    int rows = ups.executeUpdate();
                    if (rows > 0) System.out.println("✅ Employee updated.");
                    else System.out.println("Update failed.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error updating employee: " + e.getMessage());
        }
    }

    private boolean isDuplicateName(String name, int excludeId) {
        // excludeId = -1 means don't exclude any id (useful for add)
        String sql = (excludeId > 0)
                ? "SELECT COUNT(*) FROM employees WHERE LOWER(name) = LOWER(?) AND id <> ?"
                : "SELECT COUNT(*) FROM employees WHERE LOWER(name) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            if (excludeId > 0) ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking duplicate name: " + e.getMessage());
        }
        return false;
    }

    private int parseIntInput(String s, int defaultVal) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return defaultVal; }
    }

    private double parseDoubleOrDefault(String s, double defaultVal) {
        try { return Double.parseDouble(s.trim()); }
        catch (Exception e) { return defaultVal; }
    }

    private void printResultHeader() {
        System.out.println("ID | Name | Department | Salary | Created At");
        System.out.println("-----------------------------------------------------------");
    }

    private void printEmployeeRow(ResultSet rs) throws SQLException {
        System.out.printf("%d | %s | %s | %.2f | %s%n",
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("department"),
                rs.getDouble("salary"),
                rs.getTimestamp("created_at").toString()
        );
    }
}

