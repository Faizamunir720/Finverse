package com.mycompany.finverse.dao;

import com.mycompany.finverse.model.Transaction;
import com.mycompany.finverse.model.TransactionType;
import com.mycompany.finverse.util.DbConnectionManager;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionDao {

    public Transaction insert(Transaction tx) throws SQLException {
        String sql = """
            INSERT INTO transactions (user_id, type, stock_id, quantity, amount, balance_after, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = DbConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, tx.getUserId());
            ps.setString(2, tx.getType().name());
            if (tx.getStockId() == null) ps.setNull(3, Types.BIGINT);
            else ps.setLong(3, tx.getStockId());
            if (tx.getQuantity() == null) ps.setNull(4, Types.INTEGER);
            else ps.setInt(4, tx.getQuantity());
            ps.setBigDecimal(5, tx.getAmount());
            ps.setBigDecimal(6, tx.getBalanceAfter());
            LocalDateTime at = tx.getCreatedAt() != null ? tx.getCreatedAt() : LocalDateTime.now();
            ps.setTimestamp(7, Timestamp.valueOf(at));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) tx.setId(keys.getLong(1));
            }
            tx.setCreatedAt(at);
            return tx;
        }
    }

    public List<Transaction> findByUser(long userId) throws SQLException {
        String sql = """
            SELECT t.*, s.symbol FROM transactions t
            LEFT JOIN stocks s ON t.stock_id = s.id
            WHERE t.user_id = ? ORDER BY t.created_at DESC, t.id DESC
            """;
        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int countByUserAndTypes(long userId, TransactionType... types) throws SQLException {
        if (types.length == 0) return 0;
        StringBuilder in = new StringBuilder();
        for (int i = 0; i < types.length; i++) {
            if (i > 0) in.append(',');
            in.append('?');
        }
        String sql = "SELECT COUNT(*) FROM transactions WHERE user_id = ? AND type IN (" + in + ")";
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setLong(1, userId);
            for (int i = 0; i < types.length; i++) {
                ps.setString(i + 2, types[i].name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    private Transaction map(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getLong("id"));
        t.setUserId(rs.getLong("user_id"));
        t.setType(TransactionType.valueOf(rs.getString("type")));
        long sid = rs.getLong("stock_id");
        t.setStockId(rs.wasNull() ? null : sid);
        int qty = rs.getInt("quantity");
        t.setQuantity(rs.wasNull() ? null : qty);
        t.setAmount(rs.getBigDecimal("amount"));
        t.setBalanceAfter(rs.getBigDecimal("balance_after"));
        t.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        try { t.setSymbol(rs.getString("symbol")); } catch (SQLException ignored) {}
        return t;
    }
}
