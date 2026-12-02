package ua.edu.nupp.kpp.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

public class DefectServlet extends HttpServlet {
    private final DefectService service = new DefectService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String action = req.getParameter("action");
            if ("delete".equals(action)) service.delete(id(req));
            writeJson(resp, service.getAll());
        } catch (Exception e) { writeError(resp, e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            String action = req.getParameter("action");
            if ("add".equals(action) || "update".equals(action)) {
                Defect value = new Defect(
                        "update".equals(action) ? id(req) : null,
                        Long.parseLong(req.getParameter("locationId")),
                        req.getParameter("description"),
                        req.getParameter("state"),
                        Double.parseDouble(req.getParameter("f1")),
                        Double.parseDouble(req.getParameter("f2")),
                        Double.parseDouble(req.getParameter("f3")),
                        0.0
                );
                if ("add".equals(action)) service.add(value);
                else service.update(value);
            } else if ("transition".equals(action)) {
                service.changeState(id(req), DefectState.valueOf(req.getParameter("state")));
            } else {
                throw new IllegalArgumentException("Невідома операція");
            }
            writeJson(resp, service.getAll());
        } catch (Exception e) { writeError(resp, e); }
    }

    private void writeJson(HttpServletResponse resp, Object data) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        mapper.writeValue(resp.getWriter(), data);
    }

    private void writeError(HttpServletResponse resp, Exception e) throws IOException {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        writeJson(resp, Map.of("error", e.getMessage() == null ? "Помилка" : e.getMessage()));
    }

    private long id(HttpServletRequest req) { return
            Long.parseLong(req.getParameter("id")); }
}