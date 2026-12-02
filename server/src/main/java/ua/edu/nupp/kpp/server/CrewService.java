package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class CrewService {
    private static final Logger LOG=Logger.getLogger(CrewService.class.getName());
    private final CrewDAO dao=new CrewDAO();

    public List<Crew> getAll() throws SQLException {
        return dao.getAll();
    }
    public Crew getById(long id) throws SQLException {
        return dao.getById(id);
    }
    public void add(Crew c) throws SQLException {
        validate(c); dao.add(c); LOG.info("Бригаду додано");
    }
    public void update(Crew c) throws SQLException {
        validate(c); dao.update(c); LOG.info("Бригаду оновлено");
    }
    public void delete(long id) throws SQLException {
        dao.delete(id); LOG.info("Бригаду видалено");
    }
    static void validate(Crew c) {
        if(c==null || blank(c.getCode()) || blank(c.getName())) throw new IllegalArgumentException("Код і назва бригади є обов'язковими");
        if(c.getMembersCount()<=0) throw new IllegalArgumentException("Кількість учасників бригади має бути більшою за 0");
    }
    private static boolean blank(String v) { return v==null || v.isBlank(); }
}