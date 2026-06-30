package dolewaira.model;

public class Injury extends Record {
    private static final long serialVersionUID = 1L;

    private String accidentId;
    private String disabilityExtent;
    private String bodypartsAffected;
    private String disabilityStart;
    private String workReturned;
    private String daysLost;
    private String daysCharged;
    private String agencyInvolved;
    private String agencyPartInvolved;
    private String accidentType;

    public Injury(String id, String employeeId, String accidentId) {
        super(id, employeeId);
        this.accidentId = accidentId;
    }

    public String getAccidentId() {
        return accidentId;
    }

    public void setAccidentId(String accidentId) {
        this.accidentId = accidentId;
    }

    public String getDisabilityExtent() {
        return disabilityExtent;
    }

    public void setDisabilityExtent(String disabilityExtent) {
        this.disabilityExtent = disabilityExtent;
    }

    public String getBodypartsAffected() {
        return bodypartsAffected;
    }

    public void setBodypartsAffected(String bodypartsAffected) {
        this.bodypartsAffected = bodypartsAffected;
    }

    public String getDisabilityStart() {
        return disabilityStart;
    }

    public void setDisabilityStart(String disabilityStart) {
        this.disabilityStart = disabilityStart;
    }

    public String getWorkReturned() {
        return workReturned;
    }

    public void setWorkReturned(String workReturned) {
        this.workReturned = workReturned;
    }

    public String getDaysLost() {
        return daysLost;
    }

    public void setDaysLost(String daysLost) {
        this.daysLost = daysLost;
    }

    public String getDaysCharged() {
        return daysCharged;
    }

    public void setDaysCharged(String daysCharged) {
        this.daysCharged = daysCharged;
    }

    public String getAgencyInvolved() {
        return agencyInvolved;
    }

    public void setAgencyInvolved(String agencyInvolved) {
        this.agencyInvolved = agencyInvolved;
    }

    public String getAgencyPartInvolved() {
        return agencyPartInvolved;
    }

    public void setAgencyPartInvolved(String agencyPartInvolved) {
        this.agencyPartInvolved = agencyPartInvolved;
    }

    public String getAccidentType() {
        return accidentType;
    }

    public void setAccidentType(String accidentType) {
        this.accidentType = accidentType;
    }

    @Override
    public String getSummary() {
        return getId() + " - " + accidentId + " (" + getEmployeeId() + ")";
    }
}
