package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class DefectService {
    private static final Logger LOG = Logger.getLogger(DefectService.class.getName());
    private final DefectDAO dao = new DefectDAO();
    private final LocationDAO locationDAO = new LocationDAO();

    public List<Defect> getAll() throws SQLException {
        return dao.getAll();
    }

    public Defect getById(long id) throws SQLException {
        return dao.getById(id);
    }

    public void add(Defect d) throws SQLException {
        validate(d);
        requireLocation(d.getLocationId());
        String state = (d.getState() == null || d.getState().isBlank())
                ? DefectState.REPORTED.name()
                : d.getState();
        dao.add(buildDefect(d.getId(), d.getLocationId(), d.getDescription(), state, d.getF1(), d.getF2(), d.getF3()));
        LOG.info("Дефект додано");
    }

    public void update(Defect d) throws SQLException {
        if (d == null || d.getId() == null) {
            throw new IllegalArgumentException("Дефект не знайдено");
        }
        Defect old = dao.getById(d.getId());
        if (old == null) {
            throw new IllegalArgumentException("Дефект не знайдено");
        }
        validate(d);
        requireLocation(d.getLocationId());

        String targetStateStr = (d.getState() == null || d.getState().isBlank()) ? old.getState() : d.getState().trim();
        DefectState oldState = parseState(old.getState());
        DefectState nextState = parseState(targetStateStr);
        if (oldState != nextState && !isAllowedTransition(oldState, nextState)) {
            throw new IllegalArgumentException("Недопустимий перехід стану: " + oldState + " -> " + nextState);
        }

        dao.update(buildDefect(d.getId(), d.getLocationId(), d.getDescription(), nextState.name(), d.getF1(), d.getF2(), d.getF3()));
        LOG.info("Дефект оновлено");
    }

    public void delete(long id) throws SQLException {
        dao.delete(id);
        LOG.info("Дефект видалено");
    }

    public static boolean isAllowedTransition(DefectState from, DefectState to) {
        return (from == DefectState.REPORTED && to == DefectState.VERIFIED)
                || (from == DefectState.VERIFIED && to == DefectState.REPAIR_SCHEDULED)
                || (from == DefectState.REPAIR_SCHEDULED && to == DefectState.RESOLVED);
    }

    public void changeState(long id, DefectState next) throws SQLException {
        Defect current = dao.getById(id);
        if (current == null) {
            throw new IllegalArgumentException("Дефект не знайдено");
        }
        DefectState currentState = parseState(current.getState());
        if (!isAllowedTransition(currentState, next)) {
            LOG.warning("Недопустимий перехід стану: "
                    + currentState + " -> " + next);
            throw new IllegalArgumentException("Недопустимий перехід стану");
        }

        current.setState(next.name());
        dao.update(current);
        LOG.info("Змінено стан: " + currentState + " -> " + next);
    }

    private Defect buildDefect(Long id,
                               long locationId,
                               String description,
                               String state,
                               double f1,
                               double f2,
                               double f3) throws SQLException {
        Location location = locationDAO.getById(locationId);
        if (location == null) {
            throw new IllegalArgumentException("Ділянку не знайдено");
        }
        double integralIndex = RiskCalculator.calculate(f1, f2, f3);
        return new Defect(id, locationId, description, state, f1, f2, f3, integralIndex);
    }

    private static DefectState parseState(String state) {
        try {
            return DefectState.valueOf(state);
        } catch (Exception e) {
            throw new IllegalArgumentException("Поточний стан дефекту некоректний");
        }
    }

    public static void validate(Defect d) {
        if (d == null || d.getLocationId() <= 0 || d.getDescription() == null || d.getDescription().isBlank()) {
            throw new IllegalArgumentException("Дані дефекту некоректні");
        }
        if (d.getState() != null && !d.getState().isBlank()) {
            parseState(d.getState().trim());
        }
        if (d.getF1() < 0 || d.getF1() > 100 ||
                d.getF2() < 0 || d.getF2() > 100 ||
                d.getF3() < 0 || d.getF3() > 100) {
            throw new IllegalArgumentException(
                    "Фактори мають бути в діапазоні 0..100");
        }
    }

    private void requireLocation(long locationId) throws SQLException {
        if (locationDAO.getById(locationId) == null) {
            throw new IllegalArgumentException("Ділянку не знайдено");
        }
    }

}