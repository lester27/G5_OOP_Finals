package dolewaira.model;

public abstract class Person extends BaseModel {
    private static final long serialVersionUID = 1L;

    private String name;
    private String address;

    protected Person(String id, String name, String address) {
        super(id);
        this.name = name;
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
