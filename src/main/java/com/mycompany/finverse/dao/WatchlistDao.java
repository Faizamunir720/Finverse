package com.mycompany.finverse.dao;
import com.mycompany.finverse.util.DbConnectionManager; import java.sql.*; import java.util.*;
public class WatchlistDao {
 public void add(long u,long s)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("MERGE INTO watchlist(user_id,stock_id) KEY(user_id,stock_id) VALUES(?,?)")){p.setLong(1,u);p.setLong(2,s);p.executeUpdate();}}
 public void remove(long u,long s)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("DELETE FROM watchlist WHERE user_id=? AND stock_id=?")){p.setLong(1,u);p.setLong(2,s);p.executeUpdate();}}
 public List<Long> stockIds(long u)throws SQLException{List<Long> r=new ArrayList<>();try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("SELECT stock_id FROM watchlist WHERE user_id=?")){p.setLong(1,u);try(ResultSet s=p.executeQuery()){while(s.next())r.add(s.getLong(1));}}return r;}
}
