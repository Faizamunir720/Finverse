package com.mycompany.finverse.dao;

import com.mycompany.finverse.model.Holding;
import com.mycompany.finverse.util.DbConnectionManager;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HoldingDao {

    public List<Holding> findByUser(long userId) throws SQLException {
        String sql = """
            SELECT h.*, s.symbol, s.name AS stock_name, s.current_price
            FROM holdings h JOIN stocks s ON h.stock_id = s.id
            WHERE h.user_id = ? ORDER BY s.symbol
            """;
        List<Holding> list = new ArrayList<>();
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Optional<Holding> find(long userId, long stockId) throws SQLException {
        String sql = """
            SELECT h.*, s.symbol, s.name AS stock_name, s.current_price
            FROM holdings h JOIN stocks s ON h.stock_id = s.id
            WHERE h.user_id = ? AND h.stock_id = ?
            """;
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, stockId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public void upsert(long userId, long stockId, int quantity, BigDecimal avgCost) throws SQLException {
        Optional<Holding> existing = find(userId, stockId);
        if (existing.isEmpty()) {
            try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(
                    "INSERT INTO holdings (user_id, stock_id, quantity, avg_cost, opened_at) VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)")) {
                ps.setLong(1, userId);
                ps.setLong(2, stockId);
                ps.setInt(3, quantity);
                ps.setBigDecimal(4, avgCost);
                ps.executeUpdate();
            }
        } else {
            try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(
                    "UPDATE holdings SET quantity = ?, avg_cost = ? WHERE user_id = ? AND stock_id = ?")) {
                ps.setInt(1, quantity);
                ps.setBigDecimal(2, avgCost);
                ps.setLong(3, userId);
                ps.setLong(4, stockId);
                ps.executeUpdate();
            }
        }
    }

    public void delete(long userId, long stockId) throws SQLException {
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(
                "DELETE FROM holdings WHERE user_id = ? AND stock_id = ?")) {
            ps.setLong(1, userId);
            ps.setLong(2, stockId);
            ps.executeUpdate();
        }
    }

    public void markSurvivedTenPct(long userId, long stockId) throws SQLException {
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(
                "UPDATE holdings SET survived_ten_pct=TRUE WHERE user_id=? AND stock_id=?")) {
            ps.setLong(1, userId); ps.setLong(2, stockId); ps.executeUpdate();
        }
    }

    private Holding map(ResultSet rs) throws SQLException {
        Holding h = new Holding();
        h.setUserId(rs.getLong("user_id"));
        h.setStockId(rs.getLong("stock_id"));
        h.setQuantity(rs.getInt("quantity"));
        h.setAvgCost(rs.getBigDecimal("avg_cost"));
        h.setSymbol(rs.getString("symbol"));
        h.setStockName(rs.getString("stock_name"));
        h.setCurrentPrice(rs.getBigDecimal("current_price"));
        Timestamp opened = rs.getTimestamp("opened_at");
        h.setOpenedAt(opened == null ? null : opened.toLocalDateTime());
        h.setSurvivedTenPctDrop(rs.getBoolean("survived_ten_pct"));
        return h;
    }
}
