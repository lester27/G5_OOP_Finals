package dolewaira.service;

import dolewaira.db.DatabaseConnection;
import dolewaira.model.Injury;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InjuryService extends BaseService<Injury> {

    @Override
    public List<Injury> getAll() {
        List<Injury> list = new ArrayList<>();
        String sql = "SELECT * FROM Injury_Data ORDER BY Employee_ID, Accident_ID";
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
    public Injury findById(String id) {
        String sql = "SELECT * FROM Injury_Data WHERE Accident_ID = ?";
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

    public Injury create(String id, String employeeId, String accidentId, String disabilityExtent, String bodypartsAffected, String disabilityStart, String disabilityWorkReturned, Integer disabilityDaysLost, Integer disabilityDaysCharged, String agencyInvolved, String agencyPartInvolved, String accidentType) {
        String sql = "INSERT INTO Injury_Data (Employee_ID, Accident_ID, Disability_Extent, Bodyparts_Affected, Disability_Start, Disability_Work_Returned, Disability_Days_Lost, Disability_Days_Charged, Agency_Involved, Agency_Part_Involved, Accident_Type) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, employeeId);
            ps.setString(2, accidentId);
            ps.setString(3, disabilityExtent == null ? "" : disabilityExtent);
            ps.setString(4, bodypartsAffected == null ? "" : bodypartsAffected);
            ps.setDate(5, disabilityStart == null || disabilityStart.isBlank() ? null : Date.valueOf(disabilityStart));
            ps.setDate(6, disabilityWorkReturned == null || disabilityWorkReturned.isBlank() ? null : Date.valueOf(disabilityWorkReturned));
            if (disabilityDaysLost == null) {
                ps.setNull(7, java.sql.Types.INTEGER);
            } else {
                ps.setInt(7, disabilityDaysLost);
            }
            if (disabilityDaysCharged == null) {
                ps.setNull(8, java.sql.Types.INTEGER);
            } else {
                ps.setInt(8, disabilityDaysCharged);
            }
            ps.setString(9, agencyInvolved == null ? "" : agencyInvolved);
            ps.setString(10, agencyPartInvolved == null ? "" : agencyPartInvolved);
            ps.setString(11, accidentType == null ? "" : accidentType);
            ps.executeUpdate();
            Injury injury = new Injury(id, employeeId, accidentId);
            injury.setDisabilityExtent(disabilityExtent);
            injury.setBodypartsAffected(bodypartsAffected);
            injury.setDisabilityStart(disabilityStart);
            injury.setWorkReturned(disabilityWorkReturned);
            injury.setDaysLost(disabilityDaysLost == null ? null : disabilityDaysLost.toString());
            injury.setDaysCharged(disabilityDaysCharged == null ? null : disabilityDaysCharged.toString());
            injury.setAgencyInvolved(agencyInvolved);
            injury.setAgencyPartInvolved(agencyPartInvolved);
            injury.setAccidentType(accidentType);
            return injury;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean update(String id, String disabilityExtent, String bodypartsAffected) {
        String sql = "UPDATE Injury_Data SET Disability_Extent = ?, Bodyparts_Affected = ? WHERE Accident_ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, disabilityExtent == null ? "" : disabilityExtent);
            ps.setString(2, bodypartsAffected == null ? "" : bodypartsAffected);
            ps.setString(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM Injury_Data WHERE Accident_ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Injury mapRow(ResultSet rs) throws SQLException {
        Injury injury = new Injury(rs.getString("Accident_ID"), rs.getString("Employee_ID"), rs.getString("Accident_ID"));
        injury.setDisabilityExtent(rs.getString("Disability_Extent"));
        injury.setBodypartsAffected(rs.getString("Bodyparts_Affected"));
        String start = rs.getString("Disability_Start");
        if (start != null && !start.isBlank() && !start.startsWith("0000-00-00")) {
            injury.setDisabilityStart(start);
        }
        String returned = rs.getString("Disability_Work_Returned");
        if (returned != null && !returned.isBlank() && !returned.startsWith("0000-00-00")) {
            injury.setWorkReturned(returned);
        }
        injury.setDaysLost(rs.getString("Disability_Days_Lost"));
        injury.setDaysCharged(rs.getString("Disability_Days_Charged"));
        injury.setAgencyInvolved(rs.getString("Agency_Involved"));
        injury.setAgencyPartInvolved(rs.getString("Agency_Part_Involved"));
        injury.setAccidentType(rs.getString("Accident_Type"));
        return injury;
    }
}
