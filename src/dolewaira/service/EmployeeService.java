package dolewaira.service;

import dolewaira.db.DatabaseConnection;
import dolewaira.model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeService extends BaseService<Employee> {






    @Override
    public List<Employee> getAll() {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM Employee_Data ORDER BY Employee_ID";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public Employee findById(String id) {
        String sql = "SELECT * FROM Employee_Data WHERE Employee_ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public Employee create(String id, String name, String address, String establishment, int age, String sex, String civilStatus, double weeklyWage, int dependentsNo, String serviceLength, String employeeStatus, String occupation, int occupationYears) {
        String sql = "INSERT INTO Employee_Data (Employee_ID, Employee_Name, Establishment, Age, Sex, Civil_Status, Employee_Address, Weekly_Wage, Dependents_No, Service_Length, Employee_Status, Employee_Occupation, Occupation_Years) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, name);
            ps.setString(3, establishment);
            ps.setInt(4, age);
            ps.setString(5, sex);
            ps.setString(6, civilStatus);
            ps.setString(7, address == null ? "" : address);
            ps.setDouble(8, weeklyWage);
            ps.setInt(9, dependentsNo);
            ps.setString(10, serviceLength == null ? "" : serviceLength);
            ps.setString(11, employeeStatus == null ? "" : employeeStatus);
            ps.setString(12, occupation == null ? "" : occupation);
            ps.setInt(13, occupationYears);
            ps.executeUpdate();
            Employee employee = new Employee(id, name, address, establishment);
            employee.setAge(age);
            employee.setSex(sex);
            employee.setCivilStatus(civilStatus);
            employee.setWeeklyWage(weeklyWage);
            employee.setDependentsNo(dependentsNo);
            employee.setServiceLength(serviceLength);
            employee.setEmployeeStatus(employeeStatus);
            employee.setOccupation(occupation);
            employee.setOccupationYears(occupationYears);
            return employee;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean update(String id, String name, String establishment, int age, String sex, String status) {
        String sql = "UPDATE Employee_Data SET Employee_Name = ?, Establishment = ?, Age = ?, Sex = ?, Employee_Status = ? WHERE Employee_ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, establishment);
            ps.setInt(3, age);
            ps.setString(4, sex);
            ps.setString(5, status);
            ps.setString(6, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM Employee_Data WHERE Employee_ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee employee = new Employee(
                rs.getString("Employee_ID"),
                rs.getString("Employee_Name"),
                rs.getString("Employee_Address"),
                rs.getString("Establishment")
        );
        employee.setAge(rs.getInt("Age"));
        employee.setSex(rs.getString("Sex"));
        employee.setCivilStatus(rs.getString("Civil_Status"));
        employee.setWeeklyWage(rs.getDouble("Weekly_Wage"));
        employee.setDependentsNo(rs.getInt("Dependents_No"));
        employee.setServiceLength(rs.getString("Service_Length"));
        employee.setEmployeeStatus(rs.getString("Employee_Status"));
        employee.setOccupation(rs.getString("Employee_Occupation"));
        employee.setOccupationYears(rs.getInt("Occupation_Years"));
        return employee;
    }
}
