package ua.edu.nupp.kpp.server;

public class Defect {
    private Long id;
    private long locationId;
    private String description;
    private String state;
    private double f1;
    private double f2;
    private double f3;
    private double integralIndex;

    public Defect() {
    }
    public Defect(Long id,
                  long locationId,
                  String description,
                  String state,
                  double f1,
                  double f2,
                  double f3,
                  double integralIndex) {
        this.id = id;
        this.locationId = locationId;
        this.description = description;
        this.state = state;
        this.f1 = f1;
        this.f2 = f2;
        this.f3 = f3;
        this.integralIndex = integralIndex;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public long getLocationId() {
        return locationId;
    }
    public void setLocationId(long locationId) {
        this.locationId = locationId;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getState() {
        return state;
    }
    public void setState(String state) {
        this.state = state;
    }
    public double getF1() {
        return f1;
    }
    public void setF1(double f1) {
        this.f1 = f1;
    }
    public double getF2() {
        return f2;
    }
    public void setF2(double f2) {
        this.f2 = f2;
    }
    public double getF3() {
        return f3;
    }
    public void setF3(double f3) {
        this.f3 = f3;
    }
    public double getIntegralIndex() {
        return integralIndex;
    }
    public void setIntegralIndex(double integralIndex) {
        this.integralIndex = integralIndex;
    }
}