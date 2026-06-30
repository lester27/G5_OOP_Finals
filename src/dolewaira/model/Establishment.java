package dolewaira.model;

public class Establishment extends BaseModel {
    private static final long serialVersionUID = 1L;

    private String establishmentAddress;
    private String employerName;
    private int maleEmployees;
    private int femaleEmployees;

    public Establishment(String establishment, String establishmentAddress, String employerName, int maleEmployees, int femaleEmployees) {
        super(establishment);
        this.establishmentAddress = establishmentAddress;
        this.employerName = employerName;
        this.maleEmployees = maleEmployees;
        this.femaleEmployees = femaleEmployees;
    }

    public String getEstablishmentAddress() {
        return establishmentAddress;
    }

    public void setEstablishmentAddress(String establishmentAddress) {
        this.establishmentAddress = establishmentAddress;
    }

    public String getEmployerName() {
        return employerName;
    }

    public void setEmployerName(String employerName) {
        this.employerName = employerName;
    }

    public int getMaleEmployees() {
        return maleEmployees;
    }

    public void setMaleEmployees(int maleEmployees) {
        this.maleEmployees = maleEmployees;
    }

    public int getFemaleEmployees() {
        return femaleEmployees;
    }

    public void setFemaleEmployees(int femaleEmployees) {
        this.femaleEmployees = femaleEmployees;
    }

    public int getTotalEmployees() {
        return maleEmployees + femaleEmployees;
    }

    @Override
    public String getSummary() {
        return getId() + " - " + employerName;
    }
}
