package dolewaira.model;

public abstract class Record extends BaseModel {
    private static final long serialVersionUID = 1L;

    private String employeeId;

    protected Record(String id, String employeeId) {
        super(id);
        this.employeeId = employeeId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }
}
