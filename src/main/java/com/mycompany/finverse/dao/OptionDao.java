package com.mycompany.finverse.dao;

import com.mycompany.finverse.model.OptionContract;
import com.mycompany.finverse.model.OptionType;
import com.mycompany.finverse.util.DbConnectionManager;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OptionDao {

    public OptionContract create(OptionContract opt) throws SQLException {
        String sql = """
            INSERT INTO options (user_id, stock_id, option_type, strike_price, contracts,
                                 premium_paid, expiry_date, settled, payout)
            VALUES (?, ?, ?, ?, ?, ?, ?, FALSE, NULL)
            """;
        try (PreparedStatement ps = DbConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, opt.getUserId());
            ps.setLong(2, opt.getStockId());
            ps.setString(3, opt.getOptionType().name());
            ps.setBigDecimal(4, opt.getStrikePrice());
            ps.setInt(5, opt.getContracts());
            ps.setBigDecimal(6, opt.getPremiumPaid());
            ps.setDate(7, Date.valueOf(opt.getExpiryDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) opt.setId(keys.getLong(1));
            }
            return opt;
        }
    }

    public List<OptionContract> findByUser(long userId) throws SQLException {
        String sql = """
            SELECT o.*, s.symbol FROM options o
            JOIN stocks s ON o.stock_id = s.id
            WHERE o.user_id = ? ORDER BY o.expiry_date DESC
            """;
        List<OptionContract> list = new ArrayList<>();
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<OptionContract> findUnsettledExpired(LocalDate today) throws SQLException {
        String sql = """
            SELECT o.*, s.symbol FROM options o
            JOIN stocks s ON o.stock_id = s.id
            WHERE o.settled = FALSE AND o.expiry_date <= ?
            """;
        List<OptionContract> list = new ArrayList<>();
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(today));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public void markSettled(long optionId, BigDecimal payout) throws SQLException {
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(
                "UPDATE options SET settled = TRUE, payout = ? WHERE id = ?")) {
            ps.setBigDecimal(1, payout);
            ps.setLong(2, optionId);
            ps.executeUpdate();
        }
    }

    private OptionContract map(ResultSet rs) throws SQLException {
        OptionContract o = new OptionContract();
        o.setId(rs.getLong("id"));
        o.setUserId(rs.getLong("user_id"));
        o.setStockId(rs.getLong("stock_id"));
        o.setOptionType(OptionType.valueOf(rs.getString("option_type")));
        o.setStrikePrice(rs.getBigDecimal("strike_price"));
        o.setContracts(rs.getInt("contracts"));
        o.setPremiumPaid(rs.getBigDecimal("premium_paid"));
        o.setExpiryDate(rs.getDate("expiry_date").toLocalDate());
        o.setSettled(rs.getBoolean("settled"));
        o.setPayout(rs.getBigDecimal("payout"));
        try { o.setSymbol(rs.getString("symbol")); } catch (SQLException ignored) {}
        return o;
    }
}
