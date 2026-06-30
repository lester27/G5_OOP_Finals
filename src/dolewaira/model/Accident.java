package dolewaira.model;

public class Accident extends Record {
    private static final long serialVersionUID = 1L;

    private String date;
    private String time;
    private String involved;
    private String description;

    public Accident(String id, String employeeId) {
        super(id, employeeId);
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getInvolved() {
        return involved;
    }

    public void setInvolved(String involved) {
        this.involved = involved;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String getSummary() {
        return getId() + " (" + getEmployeeId() + ") " + (date != null ? date : "") ;
    }
}
