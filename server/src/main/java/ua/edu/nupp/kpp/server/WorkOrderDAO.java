package ua.edu.nupp.kpp.server;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkOrderDAO {
    private WorkOrder mapRow(ResultSet r) throws SQLException {
        return new WorkOrder(
                r.getLong("id"),
                r.getLong("defect_id"),
                r.getLong("crew_id"),
                r.getString("description"),
                r.getString("planned_date")
        );
    }

    public void add(WorkOrder w) throws SQLException {
        String sql = "INSERT INTO work_order(defect_id,crew_id,description,planned_date) VALUES(?,?,?,?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, w.getDefectId());
            p.setLong(2, w.getCrewId());
            p.setString(3, w.getDescription());
            p.setString(4, w.getPlannedDate());
            p.executeUpdate();
        }
    }

    public List<WorkOrder> getAll() throws SQLException {
        List<WorkOrder> list = new ArrayList<>();
        String sql = "SELECT id,defect_id,crew_id,description,planned_date FROM work_order ORDER BY id";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                list.add(mapRow(r));
            }
        }
        return list;
    }

    public WorkOrder getById(long id) throws SQLException {
        String sql = "SELECT id,defect_id,crew_id,description,planned_date FROM work_order WHERE id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? mapRow(r) : null;
            }
        }
    }

    public void update(WorkOrder w) throws SQLException {
        String sql = "UPDATE work_order SET defect_id=?,crew_id=?,description=?,planned_date=? WHERE id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, w.getDefectId());
            p.setLong(2, w.getCrewId());
            p.setString(3, w.getDescription());
            p.setString(4, w.getPlannedDate());
            p.setLong(5, w.getId());
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM work_order WHERE id=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }
}