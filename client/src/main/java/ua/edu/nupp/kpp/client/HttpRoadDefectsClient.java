package ua.edu.nupp.kpp.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

public class HttpRoadDefectsClient {
    private static final String BASE =
            "http://localhost:8080/road-defects-server";
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public List<Location> getLocations() {
        return Arrays.asList(read(get("/locations"), Location[].class));
    }
    public void addLocation(Location l) {
        post("/locations", "action=add"
                + "&code=" + enc(l.getCode())
                + "&name=" + enc(l.getName())
                + "&district=" + enc(l.getDistrict()));
    }
    public void updateLocation(Location l) {
        post("/locations", "action=update"
                + "&id=" + l.getId()
                + "&code=" + enc(l.getCode())
                + "&name=" + enc(l.getName())
                + "&district=" + enc(l.getDistrict()));
    }
    public void deleteLocation(long id) {
        get("/locations?action=delete&id=" + id);
    }

    public List<Defect> getDefects() {
        return Arrays.asList(read(get("/defects"), Defect[].class));
    }
    public void addDefect(Defect d) {
        post("/defects", defectForm("add", d));
    }
    public void updateDefect(Defect d) {
        post("/defects", defectForm("update", d) + "&id=" + d.getId());
    }
    public void deleteDefect(long id) {
        get("/defects?action=delete&id=" + id);
    }
    public void changeDefectState(long id, DefectState state) {
        post("/defects", "action=transition&id=" + id + "&state=" + state.name());
    }

    public List<WorkOrder> getWorkOrders() {
        return Arrays.asList(read(get("/work-orders"), WorkOrder[].class));
    }
    public void addWorkOrder(WorkOrder w) {
        post("/work-orders", workOrderForm("add", w));
    }
    public void updateWorkOrder(WorkOrder w) {
        post("/work-orders", workOrderForm("update", w) + "&id=" + w.getId());
    }
    public void deleteWorkOrder(long id) {
        get("/work-orders?action=delete&id=" + id);
    }

    public List<Crew> getCrews() {
        return Arrays.asList(read(get("/crews"), Crew[].class));
    }
    public void addCrew(Crew c) {
        post("/crews", crewForm("add", c));
    }
    public void updateCrew(Crew c) {
        post("/crews", crewForm("update", c) + "&id=" + c.getId());
    }
    public void deleteCrew(long id) {
        get("/crews?action=delete&id=" + id);
    }

    private String defectForm(String action, Defect d) {
        return "action=" + action
                + "&locationId=" + d.getLocationId()
                + "&description=" + enc(d.getDescription())
                + "&state=" + enc(d.getState())
                + "&f1=" + d.getF1()
                + "&f2=" + d.getF2()
                + "&f3=" + d.getF3();
    }

    private String workOrderForm(String action, WorkOrder w) {
        return "action=" + action
                + "&defectId=" + w.getDefectId()
                + "&crewId=" + w.getCrewId()
                + "&description=" + enc(w.getDescription())
                + "&plannedDate=" + enc(w.getPlannedDate());
    }

    private String crewForm(String action, Crew c) {
        return "action=" + action
                + "&code=" + enc(c.getCode())
                + "&name=" + enc(c.getName())
                + "&membersCount=" + c.getMembersCount();
    }

    private String get(String path) {
        HttpRequest req = HttpRequest.newBuilder(URI.create(BASE + path))
                .GET()
                .build();
        return send(req);
    }

    private String post(String path, String form) {
        HttpRequest req = HttpRequest.newBuilder(URI.create(BASE + path))
                .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
        return send(req);
    }

    private String send(HttpRequest req) {
        try {
            HttpResponse<String> r = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (r.statusCode() >= 400) {
                throw new RuntimeException(r.body());
            }
            return r.body();
        } catch (Exception e) {
            throw new RuntimeException("Помилка HTTP: " + e.getMessage(), e);
        }
    }

    private <T> T read(String json, Class<T> type) {
        try {
            return mapper.readValue(json, type);
        } catch (Exception e) {
            String preview = json == null ? "null" : json.substring(0, Math.min(json.length(), 200));
            throw new RuntimeException("Помилка JSON (" + type.getSimpleName() + "): "
                    + e.getMessage() + " | body=" + preview, e);
        }
    }

    private String enc(String s) {
        return URLEncoder.encode(s == null ? "" : s, StandardCharsets.UTF_8);
    }
}