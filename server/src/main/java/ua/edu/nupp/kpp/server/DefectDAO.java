package ua.edu.nupp.kpp.server;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DefectDAO {
    private Defect mapRow(ResultSet r) throws SQLException {
        return new Defect(
                r.getLong("id"),
                r.getLong("location_id"),
                r.getString("description"),
                r.getString("state"),
                r.getDouble("f1"),
                r.getDouble("f2"),
                r.getDouble("f3"),
                r.getDouble("integral_index")
        );
    }

    public void add(Defect d) throws SQLException {
        String sql = "INSERT INTO defect(location_id,description,state,f1,f2,f3,integral_index) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, d.getLocationId());
            p.setString(2, d.getDescription());
            p.setString(3, d.getState());
            p.setDouble(4, d.getF1());
            p.setDouble(5, d.getF2());
            p.setDouble(6, d.getF3());
            p.setDouble(7, d.getIntegralIndex());
            p.executeUpdate();
        }
    }

    public List<Defect> getAll() throws SQLException {
        List<Defect> list = new ArrayList<>();
        String sql = "SELECT id,location_id,description,state,f1,f2,f3,integral_index FROM defect ORDER BY id";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                list.add(mapRow(r));
            }
        }
        return list;
    }

    public Defect getById(long id) throws SQLException {
        String sql = "SELECT id,location_id,description,state,f1,f2,f3,integral_index FROM defect WHERE id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? mapRow(r) : null;
            }
        }
    }

    public void update(Defect d) throws SQLException {
        String sql = "UPDATE defect SET location_id=?,description=?,state=?,f1=?,f2=?,f3=?,integral_index=? WHERE id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, d.getLocationId());
            p.setString(2, d.getDescription());
            p.setString(3, d.getState());
            p.setDouble(4, d.getF1());
            p.setDouble(5, d.getF2());
            p.setDouble(6, d.getF3());
            p.setDouble(7, d.getIntegralIndex());
            p.setLong(8, d.getId());
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM defect WHERE id=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }
}