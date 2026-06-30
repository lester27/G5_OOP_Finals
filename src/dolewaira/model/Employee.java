package dolewaira.model;

public class Employee extends Person {
    private static final long serialVersionUID = 1L;

    private String establishment;
    private int age;
    private String sex;
    private String civilStatus;
    private double weeklyWage;
    private int dependentsNo;
    private String serviceLength;
    private String employeeStatus;
    private String occupation;
    private int occupationYears;

    public Employee(String id, String name, String address, String establishment) {
        super(id, name, address);
        this.establishment = establishment;
    }

    public String getEstablishment() {
        return establishment;
    }

    public void setEstablishment(String establishment) {
        this.establishment = establishment;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getCivilStatus() {
        return civilStatus;
    }

    public void setCivilStatus(String civilStatus) {
        this.civilStatus = civilStatus;
    }

    public double getWeeklyWage() {
        return weeklyWage;
    }

    public void setWeeklyWage(double weeklyWage) {
        this.weeklyWage = weeklyWage;
    }

    public int getDependentsNo() {
        return dependentsNo;
    }

    public void setDependentsNo(int dependentsNo) {
        this.dependentsNo = dependentsNo;
    }

    public String getServiceLength() {
        return serviceLength;
    }

    public void setServiceLength(String serviceLength) {
        this.serviceLength = serviceLength;
    }

    public String getEmployeeStatus() {
        return employeeStatus;
    }

    public void setEmployeeStatus(String employeeStatus) {
        this.employeeStatus = employeeStatus;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public int getOccupationYears() {
        return occupationYears;
    }

    public void setOccupationYears(int occupationYears) {
        this.occupationYears = occupationYears;
    }

    @Override
    public String getSummary() {
        return getName() + " (" + getId() + ")";
    }
}
