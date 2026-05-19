package halisaha.dao;

import halisaha.db.DBConnection;
import halisaha.model.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlayerDAO {

    public List<Player> findAll() throws SQLException {
        return search("");
    }

    public List<Player> search(String term) throws SQLException {
        String sql = "SELECT id, full_name, phone, position, skill_rating, notes "
                   + "FROM players WHERE full_name LIKE ? OR phone LIKE ? "
                   + "ORDER BY full_name";
        List<Player> list = new ArrayList<>();
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            String like = "%" + (term == null ? "" : term) + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Player findById(int id) throws SQLException {
        String sql = "SELECT id, full_name, phone, position, skill_rating, notes FROM players WHERE id = ?";
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(Player p) throws SQLException {
        String sql = "INSERT INTO players (full_name, phone, position, skill_rating, notes) VALUES (?,?,?,?,?)";
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getFullName());
            ps.setString(2, p.getPhone());
            ps.setString(3, p.getPosition());
            ps.setInt(4, p.getSkillRating());
            ps.setString(5, p.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    p.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public void update(Player p) throws SQLException {
        String sql = "UPDATE players SET full_name=?, phone=?, position=?, skill_rating=?, notes=? WHERE id=?";
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getFullName());
            ps.setString(2, p.getPhone());
            ps.setString(3, p.getPosition());
            ps.setInt(4, p.getSkillRating());
            ps.setString(5, p.getNotes());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM players WHERE id = ?";
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Player map(ResultSet rs) throws SQLException {
        return new Player(
            rs.getInt("id"),
            rs.getString("full_name"),
            rs.getString("phone"),
            rs.getString("position"),
            rs.getInt("skill_rating"),
            rs.getString("notes")
        );
    }
}
