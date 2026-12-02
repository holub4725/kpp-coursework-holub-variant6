package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class LocationService {
    private static final Logger LOG=Logger.getLogger(LocationService.class.getName());
    private final LocationDAO dao=new LocationDAO();

    public List<Location> getAll() throws SQLException {
        return dao.getAll();
    }
    public Location getById(long id) throws SQLException {
        return dao.getById(id);
    }
    public void add(Location l) throws SQLException {
        validate(l); dao.add(l); LOG.info("Локація додано");
    }
    public void update(Location l) throws SQLException {
        validate(l); dao.update(l); LOG.info("Локація оновлено");
    }
    public void delete(long id) throws SQLException {
        dao.delete(id); LOG.info("Локація видалено");
    }
    static void validate(Location l) {
        if(l==null || blank(l.getCode()) || blank(l.getName()) || blank(l.getDistrict())) throw new IllegalArgumentException("Усі поля локації є обов'язковими");
    }
    private static boolean blank(String v) { return v==null || v.isBlank(); }
}
