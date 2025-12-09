package exrc.atelier_formation.dao;

import exrc.atelier_formation.model.Formation;
import exrc.atelier_formation.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FormationDAO {

    public List<Formation> findAll() {
        List<Formation> list = new ArrayList<>();
        String sql = "SELECT id, name FROM Formation";

        try {
            Connection cn = DBConnection.getInstance().getConnection();
            Statement st = cn.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                list.add(new Formation(
                        rs.getString("id"),
                        rs.getString("name")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void insert(Formation f) throws SQLException {
        String sql = "INSERT INTO Formation(id, name) VALUES(?, ?)";
        Connection cn = DBConnection.getInstance().getConnection();
        PreparedStatement ps = cn.prepareStatement(sql);
        ps.setString(1, f.getId());
        ps.setString(2, f.getName());
        ps.executeUpdate();
    }

    public void update(Formation f) throws SQLException {
        String sql = "UPDATE Formation SET name=? WHERE id=?";
        Connection cn = DBConnection.getInstance().getConnection();
        PreparedStatement ps = cn.prepareStatement(sql);
        ps.setString(1, f.getName());
        ps.setString(2, f.getId());
        ps.executeUpdate();
    }

    public void delete(String id) throws SQLException {
        // ATTENTION : fk sur Student → supprime d’abord les étudiants ou mets ON DELETE CASCADE
        String sql = "DELETE FROM Formation WHERE id=?";
        Connection cn = DBConnection.getInstance().getConnection();
        PreparedStatement ps = cn.prepareStatement(sql);
        ps.setString(1, id);
        ps.executeUpdate();
    }
}