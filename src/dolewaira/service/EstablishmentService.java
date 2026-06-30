package dolewaira.service;

import dolewaira.db.DatabaseConnection;
import dolewaira.model.Establishment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EstablishmentService extends BaseService<Establishment> {

    @Override
    public List<Establishment> getAll() {
        List<Establishment> list = new ArrayList<>();
        String sql = "SELECT * FROM Establishment_Data ORDER BY Establishment";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Establishment establishment = new Establishment(
                        rs.getString("Establishment"),
                        rs.getString("Establishment_Address"),
                        rs.getString("Employer_Name"),
                        rs.getInt("Male_Employees"),
                        rs.getInt("Female_Employees")
                );
                list.add(establishment);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public Establishment findById(String id) {
        String sql = "SELECT * FROM Establishment_Data WHERE Establishment = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Establishment(
                            rs.getString("Establishment"),
                            rs.getString("Establishment_Address"),
                            rs.getString("Employer_Name"),
                            rs.getInt("Male_Employees"),
                            rs.getInt("Female_Employees")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public Establishment create(String id, String address, String employer, int maleEmployees, int femaleEmployees) {
        String sql = "INSERT INTO Establishment_Data (Establishment, Establishment_Address, Employer_Name, Male_Employees, Female_Employees) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, address);
            ps.setString(3, employer);
            ps.setInt(4, Math.max(maleEmployees, 0));
            ps.setInt(5, Math.max(femaleEmployees, 0));
            ps.executeUpdate();
            return new Establishment(id, address, employer, maleEmployees, femaleEmployees);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean update(String id, String address, String employer, int maleEmployees, int femaleEmployees) {
        String sql = "UPDATE Establishment_Data SET Establishment_Address = ?, Employer_Name = ?, Male_Employees = ?, Female_Employees = ? WHERE Establishment = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, address);
            ps.setString(2, employer);
            ps.setInt(3, Math.max(maleEmployees, 0));
            ps.setInt(4, Math.max(femaleEmployees, 0));
            ps.setString(5, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM Establishment_Data WHERE Establishment = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
