package dolewaira.service;

import dolewaira.db.DatabaseConnection;
import dolewaira.model.Accident;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class AccidentService extends BaseService<Accident> {



    @Override
    public List<Accident> getAll() {
        List<Accident> list = new ArrayList<>();
        String sql = "SELECT * FROM Employee_Accident_Data ORDER BY Accident_Date DESC";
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
    public Accident findById(String id) {
        String sql = "SELECT * FROM Employee_Accident_Data WHERE Accident_ID = ?";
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

    public Accident create(String id, String employeeId, String dateValue, String timeValue, String involved, String description) {
        String sql = "INSERT INTO Employee_Accident_Data (Employee_ID, Accident_ID, Accident_Date, Accident_Time, Accident_Involved, Accident_Description) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, employeeId);
            ps.setString(2, id);
            ps.setDate(3, dateValue == null || dateValue.isBlank() ? null : Date.valueOf(dateValue));
            ps.setTime(4, timeValue == null || timeValue.isBlank() ? null : Time.valueOf(timeValue));
            ps.setString(5, involved == null ? "" : involved);
            ps.setString(6, description == null ? "" : description);
            ps.executeUpdate();
            Accident accident = new Accident(id, employeeId);
            accident.setDate(dateValue);
            accident.setTime(timeValue);
            accident.setInvolved(involved);
            accident.setDescription(description);
            return accident;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean update(String id, String dateValue, String timeValue, String involved, String description) {
        String sql = "UPDATE Employee_Accident_Data SET Accident_Date = ?, Accident_Time = ?, Accident_Involved = ?, Accident_Description = ? WHERE Accident_ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, dateValue == null || dateValue.isBlank() ? null : Date.valueOf(dateValue));
            ps.setTime(2, timeValue == null || timeValue.isBlank() ? null : Time.valueOf(timeValue));
            ps.setString(3, involved == null ? "" : involved);
            ps.setString(4, description == null ? "" : description);
            ps.setString(5, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM Employee_Accident_Data WHERE Accident_ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Accident mapRow(ResultSet rs) throws SQLException {
        Accident accident = new Accident(rs.getString("Accident_ID"), rs.getString("Employee_ID"));
        String date = rs.getString("Accident_Date");
        if (date != null && !date.isBlank() && !date.startsWith("0000-00-00")) {
            accident.setDate(date);
        }
        String time = rs.getString("Accident_Time");
        if (time != null && !time.isBlank() && !time.startsWith("00:00:00")) {
            accident.setTime(time);
        }
        accident.setInvolved(rs.getString("Accident_Involved"));
        accident.setDescription(rs.getString("Accident_Description"));
        return accident;
    }
}
