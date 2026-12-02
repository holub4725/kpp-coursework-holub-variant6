package ua.edu.nupp.kpp.server;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CrewDAO {
    private Crew mapRow(ResultSet r) throws SQLException {
        return new Crew(
                r.getLong("id"),
                r.getString("code"),
                r.getString("name"),
                r.getInt("members_count")
        );
    }

    public void add(Crew cr) throws SQLException {
        String sql = "INSERT INTO crew(code,name,members_count) VALUES(?,?,?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, cr.getCode());
            p.setString(2, cr.getName());
            p.setInt(3, cr.getMembersCount());
            p.executeUpdate();
        }
    }

    public List<Crew> getAll() throws SQLException {
        List<Crew> list = new ArrayList<>();
        String sql = "SELECT id,code,name,members_count FROM crew ORDER BY id";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                list.add(mapRow(r));
            }
        }
        return list;
    }

    public Crew getById(long id) throws SQLException {
        String sql = "SELECT id,code,name,members_count FROM crew WHERE id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? mapRow(r) : null;
            }
        }
    }

    public void update(Crew cr) throws SQLException {
        String sql = "UPDATE crew SET code=?,name=?,members_count=? WHERE id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, cr.getCode());
            p.setString(2, cr.getName());
            p.setInt(3, cr.getMembersCount());
            p.setLong(4, cr.getId());
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM crew WHERE id=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }
}