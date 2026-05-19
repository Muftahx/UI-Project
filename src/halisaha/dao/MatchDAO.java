package halisaha.dao;

import halisaha.db.DBConnection;
import halisaha.model.Match;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MatchDAO {

    private static final String SELECT_BASE =
        "SELECT m.id, m.match_date, m.location, "
      + "       m.home_team_id, m.away_team_id, "
      + "       ht.name AS home_name, at.name AS away_name, "
      + "       m.home_score, m.away_score, m.status, m.notes "
      + "FROM matches m "
      + "JOIN teams ht ON ht.id = m.home_team_id "
      + "JOIN teams at ON at.id = m.away_team_id ";

    public List<Match> findAll(String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        boolean filtered = statusFilter != null && !statusFilter.isEmpty() && !"TÜMÜ".equals(statusFilter);
        if (filtered) sql.append("WHERE m.status = ? ");
        sql.append("ORDER BY m.match_date DESC");

        List<Match> list = new ArrayList<>();
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            if (filtered) ps.setString(1, statusFilter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(Match m) throws SQLException {
        String sql = "INSERT INTO matches "
                   + "(match_date, location, home_team_id, away_team_id, home_score, away_score, status, notes) "
                   + "VALUES (?,?,?,?,?,?,?,?)";
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, m);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    m.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public void update(Match m) throws SQLException {
        String sql = "UPDATE matches SET match_date=?, location=?, home_team_id=?, away_team_id=?, "
                   + "home_score=?, away_score=?, status=?, notes=? WHERE id=?";
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, m);
            ps.setInt(9, m.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM matches WHERE id = ?";
        Connection c = DBConnection.get();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void bind(PreparedStatement ps, Match m) throws SQLException {
        ps.setTimestamp(1, Timestamp.valueOf(m.getMatchDate()));
        ps.setString(2, m.getLocation());
        ps.setInt(3, m.getHomeTeamId());
        ps.setInt(4, m.getAwayTeamId());
        ps.setInt(5, m.getHomeScore());
        ps.setInt(6, m.getAwayScore());
        ps.setString(7, m.getStatus());
        ps.setString(8, m.getNotes());
    }

    private Match map(ResultSet rs) throws SQLException {
        Match m = new Match();
        m.setId(rs.getInt("id"));
        Timestamp ts = rs.getTimestamp("match_date");
        m.setMatchDate(ts == null ? null : ts.toLocalDateTime());
        m.setLocation(rs.getString("location"));
        m.setHomeTeamId(rs.getInt("home_team_id"));
        m.setAwayTeamId(rs.getInt("away_team_id"));
        m.setHomeTeamName(rs.getString("home_name"));
        m.setAwayTeamName(rs.getString("away_name"));
        m.setHomeScore(rs.getInt("home_score"));
        m.setAwayScore(rs.getInt("away_score"));
        m.setStatus(rs.getString("status"));
        m.setNotes(rs.getString("notes"));
        return m;
    }
}
