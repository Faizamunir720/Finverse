package com.mycompany.finverse.dao;

import com.mycompany.finverse.model.*;
import com.mycompany.finverse.util.DbConnectionManager;
import java.sql.*; import java.time.LocalDateTime; import java.util.*;

public class OrderDao {
    public Order insert(Order o) throws SQLException {
        String q="INSERT INTO orders(user_id,stock_id,order_type,target_price,quantity,status,created_at) VALUES(?,?,?,?,?,?,?)";
        try (PreparedStatement p=DbConnectionManager.getConnection().prepareStatement(q,Statement.RETURN_GENERATED_KEYS)) {
            p.setLong(1,o.getUserId());p.setLong(2,o.getStockId());p.setString(3,o.getOrderType().name());p.setBigDecimal(4,o.getTargetPrice());p.setInt(5,o.getQuantity());p.setString(6,o.getStatus().name());
            LocalDateTime now=o.getCreatedAt()==null?LocalDateTime.now():o.getCreatedAt();p.setTimestamp(7,Timestamp.valueOf(now));p.executeUpdate();
            try(ResultSet k=p.getGeneratedKeys()){if(k.next())o.setId(k.getLong(1));}o.setCreatedAt(now);return o;
        }
    }
    public List<Order> pending() throws SQLException { return query("SELECT o.*,s.symbol FROM orders o JOIN stocks s ON s.id=o.stock_id WHERE status='PENDING'",0); }
    public List<Order> byUser(long id) throws SQLException { return query("SELECT o.*,s.symbol FROM orders o JOIN stocks s ON s.id=o.stock_id WHERE o.user_id=?",id); }
    private List<Order> query(String q,long id)throws SQLException{List<Order> r=new ArrayList<>();try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement(q)){if(id!=0)p.setLong(1,id);try(ResultSet s=p.executeQuery()){while(s.next())r.add(map(s));}}return r;}
    public void status(long id,OrderStatus status)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("UPDATE orders SET status=?,filled_at=? WHERE id=?")){p.setString(1,status.name());if(status==OrderStatus.FILLED)p.setTimestamp(2,Timestamp.valueOf(LocalDateTime.now()));else p.setNull(2,Types.TIMESTAMP);p.setLong(3,id);p.executeUpdate();}}
    public void deleteAllForUser(long userId)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("DELETE FROM orders WHERE user_id=?")){p.setLong(1,userId);p.executeUpdate();}}
    private Order map(ResultSet s)throws SQLException{Order o=new Order();o.setId(s.getLong("id"));o.setUserId(s.getLong("user_id"));o.setStockId(s.getLong("stock_id"));o.setSymbol(s.getString("symbol"));o.setOrderType(OrderType.valueOf(s.getString("order_type")));o.setTargetPrice(s.getBigDecimal("target_price"));o.setQuantity(s.getInt("quantity"));o.setStatus(OrderStatus.valueOf(s.getString("status")));o.setCreatedAt(s.getTimestamp("created_at").toLocalDateTime());Timestamp t=s.getTimestamp("filled_at");o.setFilledAt(t==null?null:t.toLocalDateTime());return o;}
}
