package halisaha.dao;

import halisaha.db.DBConnection;
import halisaha.model.Player;
import halisaha.model.Team;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TeamDAO {

    public List<Team> findAll() throws SQLException {
        String sql = "SELECT id, name, color, created_at FROM teams ORDER BY name";
        List<Team> list = new ArrayList<>();
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Date d = rs.getDate("created_at");
                list.add(new Team(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("color"),
                    d == null ? null : d.toLocalDate()
                ));
            }
        }
        return list;
    }

    public int insert(Team t) throws SQLException {
        String sql = "INSERT INTO teams (name, color) VALUES (?, ?)";
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getColor());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    t.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public void update(Team t) throws SQLException {
        String sql = "UPDATE teams SET name=?, color=? WHERE id=?";
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getColor());
            ps.setInt(3, t.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM teams WHERE id = ?";
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Player> findPlayersInTeam(int teamId) throws SQLException {
        String sql = "SELECT p.id, p.full_name, p.phone, p.position, p.skill_rating, p.notes "
                   + "FROM players p JOIN team_players tp ON p.id = tp.player_id "
                   + "WHERE tp.team_id = ? ORDER BY p.full_name";
        return queryPlayers(sql, teamId);
    }

    public List<Player> findPlayersNotInTeam(int teamId) throws SQLException {
        String sql = "SELECT id, full_name, phone, position, skill_rating, notes "
                   + "FROM players WHERE id NOT IN ("
                   + "  SELECT player_id FROM team_players WHERE team_id = ?"
                   + ") ORDER BY full_name";
        return queryPlayers(sql, teamId);
    }

    public void addPlayerToTeam(int teamId, int playerId) throws SQLException {
        String sql = "INSERT IGNORE INTO team_players (team_id, player_id) VALUES (?, ?)";
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, teamId);
            ps.setInt(2, playerId);
            ps.executeUpdate();
        }
    }

    public void removePlayerFromTeam(int teamId, int playerId) throws SQLException {
        String sql = "DELETE FROM team_players WHERE team_id = ? AND player_id = ?";
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, teamId);
            ps.setInt(2, playerId);
            ps.executeUpdate();
        }
    }

    private List<Player> queryPlayers(String sql, int teamId) throws SQLException {
        List<Player> list = new ArrayList<>();
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, teamId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Player(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("phone"),
                        rs.getString("position"),
                        rs.getInt("skill_rating"),
                        rs.getString("notes")
                    ));
                }
            }
        }
        return list;
    }
}
