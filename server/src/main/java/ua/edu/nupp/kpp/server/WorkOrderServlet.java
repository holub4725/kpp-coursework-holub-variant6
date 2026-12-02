package ua.edu.nupp.kpp.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

public class WorkOrderServlet extends HttpServlet {
    private final WorkOrderService service = new WorkOrderService();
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
            WorkOrder value = new WorkOrder(
                    "update".equals(action) ? id(req) : null,
                    Long.parseLong(req.getParameter("defectId")),
                    Long.parseLong(req.getParameter("crewId")),
                    req.getParameter("description"),
                    req.getParameter("plannedDate")
            );
            if ("add".equals(action)) service.add(value);
            else if ("update".equals(action)) service.update(value);
            else throw new IllegalArgumentException("Невідома операція");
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