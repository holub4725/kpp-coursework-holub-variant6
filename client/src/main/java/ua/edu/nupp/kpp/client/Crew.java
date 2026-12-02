package ua.edu.nupp.kpp.client;

public class Crew {
    private Long id;
    private String code;
    private String name;
    private int membersCount;

    public Crew() {
    }
    public Crew(Long id, String code, String name, int membersCount) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.membersCount = membersCount;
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
    public int getMembersCount() {
        return membersCount;
    }
    public void setMembersCount(int membersCount) {
        this.membersCount = membersCount;
    }
    public String getSpecialization() {
        return null;
    }
    public String getPhone() {
        return null;
    }
}
