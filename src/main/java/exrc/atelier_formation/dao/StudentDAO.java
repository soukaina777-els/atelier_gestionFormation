package exrc.atelier_formation.dao;

import exrc.atelier_formation.model.Student;
import exrc.atelier_formation.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public List<Student> findByFormation(String formationId) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT id, name, moyenne, formation_id FROM Student WHERE formation_id=?";

        try {
            Connection cn = DBConnection.getInstance().getConnection();
            PreparedStatement ps = cn.prepareStatement(sql);
            ps.setString(1, formationId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Student(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getFloat("moyenne"),
                        rs.getString("formation_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void insert(Student s) throws Exception {
        if (s.getMoyenne() < 0 || s.getMoyenne() > 20) {
            throw new Exception("La moyenne doit être comprise entre 0 et 20.");
        }

        String sql = "INSERT INTO Student(id, name, moyenne, formation_id) VALUES(?,?,?,?)";
        Connection cn = DBConnection.getInstance().getConnection();
        PreparedStatement ps = cn.prepareStatement(sql);
        ps.setString(1, s.getId());
        ps.setString(2, s.getName());
        ps.setFloat(3, s.getMoyenne());
        ps.setString(4, s.getFormationId());
        ps.executeUpdate();
    }

    public void update(Student s) throws Exception {
        if (s.getMoyenne() < 0 || s.getMoyenne() > 20) {
            throw new Exception("La moyenne doit être comprise entre 0 et 20.");
        }

        String sql = "UPDATE Student SET name=?, moyenne=? WHERE id=?";
        Connection cn = DBConnection.getInstance().getConnection();
        PreparedStatement ps = cn.prepareStatement(sql);
        ps.setString(1, s.getName());
        ps.setFloat(2, s.getMoyenne());
        ps.setString(3, s.getId());
        ps.executeUpdate();
    }

    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM Student WHERE id=?";
        Connection cn = DBConnection.getInstance().getConnection();
        PreparedStatement ps = cn.prepareStatement(sql);
        ps.setString(1, id);
        ps.executeUpdate();
    }
}
