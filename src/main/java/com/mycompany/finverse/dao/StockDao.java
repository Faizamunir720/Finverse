package com.mycompany.finverse.dao;

import com.mycompany.finverse.model.MarketMode;
import com.mycompany.finverse.model.Stock;
import com.mycompany.finverse.util.DbConnectionManager;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StockDao {

    public Stock create(Stock stock) throws SQLException {
        String sql = "INSERT INTO stocks (symbol, name, current_price, mode, dividend_yield, day_high, day_low, pending_news_impact) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DbConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, stock.getSymbol().toUpperCase());
            ps.setString(2, stock.getName());
            ps.setBigDecimal(3, stock.getCurrentPrice());
            ps.setString(4, stock.getMode().name());
            ps.setBigDecimal(5, stock.getDividendYield()); ps.setBigDecimal(6, stock.getDayHigh());
            ps.setBigDecimal(7, stock.getDayLow()); ps.setBigDecimal(8, stock.getPendingNewsImpact());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    stock.setId(keys.getLong(1));
                }
            }
            return stock;
        }
    }

    public List<Stock> findAll() throws SQLException {
        List<Stock> list = new ArrayList<>();
        try (Statement st = DbConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM stocks ORDER BY symbol")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Optional<Stock> findById(long id) throws SQLException {
        try (PreparedStatement ps = DbConnectionManager.getConnection()
                .prepareStatement("SELECT * FROM stocks WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public Optional<Stock> findBySymbol(String symbol) throws SQLException {
        try (PreparedStatement ps = DbConnectionManager.getConnection()
                .prepareStatement("SELECT * FROM stocks WHERE UPPER(symbol) = UPPER(?)")) {
            ps.setString(1, symbol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public void updatePrice(long stockId, BigDecimal price) throws SQLException {
        try (PreparedStatement ps = DbConnectionManager.getConnection()
                .prepareStatement("UPDATE stocks SET current_price = ? WHERE id = ?")) {
            ps.setBigDecimal(1, price);
            ps.setLong(2, stockId);
            ps.executeUpdate();
        }
    }

    public void updateMarketFields(Stock stock) throws SQLException {
        String sql = "UPDATE stocks SET current_price=?, dividend_yield=?, day_high=?, day_low=?, pending_news_impact=? WHERE id=?";
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setBigDecimal(1, stock.getCurrentPrice()); ps.setBigDecimal(2, stock.getDividendYield());
            ps.setBigDecimal(3, stock.getDayHigh()); ps.setBigDecimal(4, stock.getDayLow());
            ps.setBigDecimal(5, stock.getPendingNewsImpact()); ps.setLong(6, stock.getId()); ps.executeUpdate();
        }
    }

    public void updateDividendYield(long stockId, BigDecimal yield) throws SQLException {
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(
                "UPDATE stocks SET dividend_yield=? WHERE id=?")) {
            ps.setBigDecimal(1, yield); ps.setLong(2, stockId); ps.executeUpdate();
        }
    }

    public void updateMode(long stockId, MarketMode mode) throws SQLException {
        try (PreparedStatement ps = DbConnectionManager.getConnection()
                .prepareStatement("UPDATE stocks SET mode = ? WHERE id = ?")) {
            ps.setString(1, mode.name());
            ps.setLong(2, stockId);
            ps.executeUpdate();
        }
    }

    public void setGlobalMode(MarketMode mode) throws SQLException {
        try (PreparedStatement ps = DbConnectionManager.getConnection()
                .prepareStatement("UPDATE stocks SET mode = ?")) {
            ps.setString(1, mode.name());
            ps.executeUpdate();
        }
    }

    private Stock map(ResultSet rs) throws SQLException {
        Stock s = new Stock();
        s.setId(rs.getLong("id"));
        s.setSymbol(rs.getString("symbol"));
        s.setName(rs.getString("name"));
        s.setCurrentPrice(rs.getBigDecimal("current_price"));
        s.setMode(MarketMode.valueOf(rs.getString("mode")));
        s.setDividendYield(rs.getBigDecimal("dividend_yield")); s.setDayHigh(rs.getBigDecimal("day_high"));
        s.setDayLow(rs.getBigDecimal("day_low")); s.setPendingNewsImpact(rs.getBigDecimal("pending_news_impact"));
        return s;
    }
}
