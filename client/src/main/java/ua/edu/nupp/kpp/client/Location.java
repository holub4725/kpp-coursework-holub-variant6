package ua.edu.nupp.kpp.client;

public class Location {
    private Long id;
    private String code;
    private String name;
    private String district;

    public Location() {
    }
    public Location(Long id,
                    String code,
                    String name,
                    String district) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.district = district;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDistrict() {
        return district;
    }
    public void setDistrict(String district) {
        this.district = district;
    }
}
