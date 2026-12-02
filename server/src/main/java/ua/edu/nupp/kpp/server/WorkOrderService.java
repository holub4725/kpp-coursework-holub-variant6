package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class WorkOrderService {
    private static final Logger LOG=Logger.getLogger(WorkOrderService.class.getName());
    private final WorkOrderDAO dao=new WorkOrderDAO();
    private final DefectDAO defectDAO=new DefectDAO();
    private final CrewDAO crewDAO=new CrewDAO();
    public List<WorkOrder> getAll() throws SQLException { return dao.getAll(); }
    public WorkOrder getById(long id) throws SQLException { return dao.getById(id); }
    public void add(WorkOrder w) throws SQLException {
        validate(w);
        requireDefect(w.getDefectId());
        requireCrew(w.getCrewId());
        dao.add(w);
        LOG.info("Наряд додано");
    }
    public void update(WorkOrder w) throws SQLException {
        validate(w);
        requireDefect(w.getDefectId());
        requireCrew(w.getCrewId());
        dao.update(w);
        LOG.info("Наряд оновлено");
    }
    public void delete(long id) throws SQLException {
        dao.delete(id); LOG.info("Наряд видалено");
    }
    static void validate(WorkOrder w) {
        if(w==null || w.getDefectId()<=0 || w.getCrewId()<=0) throw new IllegalArgumentException("Ідентифікатори наряду некоректні");
        if(w.getDescription()==null || w.getDescription().isBlank() || w.getPlannedDate()==null || w.getPlannedDate().isBlank()) throw new IllegalArgumentException("Опис і планова дата наряду є обов'язковими");
    }
    private void requireDefect(long id) throws SQLException { if(defectDAO.getById(id)==null) throw new IllegalArgumentException("Дефект не знайдено"); }
    private void requireCrew(long id) throws SQLException { if(crewDAO.getById(id)==null) throw new IllegalArgumentException("Бригаду не знайдено"); }
}
