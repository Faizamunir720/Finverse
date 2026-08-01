package com.mycompany.finverse.dao;

import com.mycompany.finverse.model.NewsEvent;
import com.mycompany.finverse.util.DbConnectionManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NewsEventDao {
    public NewsEvent insert(NewsEvent e) throws SQLException {
        try (PreparedStatement p = DbConnectionManager.getConnection().prepareStatement(
                "INSERT INTO news_events(stock_id,headline,price_impact,created_at) VALUES(?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            if (e.getStockId() == null) {
                p.setNull(1, Types.BIGINT);
            } else {
                p.setLong(1, e.getStockId());
            }
            p.setString(2, e.getHeadline());
            p.setBigDecimal(3, e.getPriceImpact());
            LocalDateTime now = e.getCreatedAt() == null ? LocalDateTime.now() : e.getCreatedAt();
            p.setTimestamp(4, Timestamp.valueOf(now));
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) {
                if (k.next()) {
                    e.setId(k.getLong(1));
                }
            }
            e.setCreatedAt(now);
            return e;
        }
    }

    public List<NewsEvent> recent(int limit) throws SQLException {
        String sql = """
                SELECT n.*, s.symbol FROM news_events n
                LEFT JOIN stocks s ON n.stock_id = s.id
                ORDER BY n.created_at DESC LIMIT ?
                """;
        List<NewsEvent> events = new ArrayList<>();
        try (PreparedStatement p = DbConnectionManager.getConnection().prepareStatement(sql)) {
            p.setInt(1, limit);
            try (ResultSet s = p.executeQuery()) {
                while (s.next()) {
                    NewsEvent e = new NewsEvent();
                    e.setId(s.getLong("id"));
                    long stock = s.getLong("stock_id");
                    e.setStockId(s.wasNull() ? null : stock);
                    e.setHeadline(s.getString("headline"));
                    e.setPriceImpact(s.getBigDecimal("price_impact"));
                    e.setCreatedAt(s.getTimestamp("created_at").toLocalDateTime());
                    e.setSymbol(s.getString("symbol"));
                    events.add(e);
                }
            }
        }
        return events;
    }
}
