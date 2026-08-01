package com.mycompany.finverse.dao;

import com.mycompany.finverse.util.DbConnectionManager;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PortfolioSnapshotDao {

    public void insert(long userId, BigDecimal totalValue) throws SQLException {
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(
                "INSERT INTO portfolio_snapshots (user_id, total_value, created_at) VALUES (?, ?, ?)")) {
            ps.setLong(1, userId);
            ps.setBigDecimal(2, totalValue);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        }
    }

    public Map<LocalDateTime, BigDecimal> history(long userId, int limit) throws SQLException {
        String sql = """
            SELECT created_at, total_value FROM portfolio_snapshots
            WHERE user_id = ? ORDER BY created_at ASC
            """;
        // Keep last N by loading then trimming if needed
        List<Map.Entry<LocalDateTime, BigDecimal>> all = new ArrayList<>();
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    all.add(Map.entry(
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getBigDecimal("total_value")));
                }
            }
        }
        if (all.size() > limit) {
            all = all.subList(all.size() - limit, all.size());
        }
        Map<LocalDateTime, BigDecimal> map = new LinkedHashMap<>();
        for (var e : all) map.put(e.getKey(), e.getValue());
        return map;
    }
}
