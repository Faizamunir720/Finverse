package com.mycompany.finverse.dao;
import com.mycompany.finverse.model.*; import com.mycompany.finverse.util.DbConnectionManager;
import java.math.BigDecimal; import java.sql.*; import java.time.*; import java.util.*;
public class GamificationDao {
 public void xp(long u,int a,String r)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("INSERT INTO xp_events(user_id,amount,reason,created_at) VALUES(?,?,?,CURRENT_TIMESTAMP)")){p.setLong(1,u);p.setInt(2,a);p.setString(3,r);p.executeUpdate();}}
 public void badge(Badge b)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("MERGE INTO badges(code,name,description) KEY(code) VALUES(?,?,?)")){p.setString(1,b.getCode());p.setString(2,b.getName());p.setString(3,b.getDescription());p.executeUpdate();}}
 public boolean awardBadge(long u,String c)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("MERGE INTO user_badges(user_id,badge_code,earned_at) KEY(user_id,badge_code) VALUES(?,?,CURRENT_TIMESTAMP)")){p.setLong(1,u);p.setString(2,c);return p.executeUpdate()>0;}}
 public int badgeCount(long u)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("SELECT COUNT(*) FROM user_badges WHERE user_id=?")){p.setLong(1,u);try(ResultSet s=p.executeQuery()){s.next();return s.getInt(1);}}}
 public void quest(Quest q)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("MERGE INTO quests(code,title,description,xp_reward,condition_type) KEY(code) VALUES(?,?,?,?,?)")){p.setString(1,q.getCode());p.setString(2,q.getTitle());p.setString(3,q.getDescription());p.setInt(4,q.getXpReward());p.setString(5,q.getConditionType());p.executeUpdate();}}
 public List<Quest> quests()throws SQLException{List<Quest> r=new ArrayList<>();try(Statement p=DbConnectionManager.getConnection().createStatement();ResultSet s=p.executeQuery("SELECT * FROM quests")){while(s.next()){Quest q=new Quest();q.setId(s.getLong("id"));q.setCode(s.getString("code"));q.setTitle(s.getString("title"));q.setDescription(s.getString("description"));q.setXpReward(s.getInt("xp_reward"));q.setConditionType(s.getString("condition_type"));r.add(q);}}return r;}
 public boolean completeQuest(long u,long q)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("MERGE INTO user_quests(user_id,quest_id,status,completed_at) KEY(user_id,quest_id) VALUES(?,?,'COMPLETE',CURRENT_TIMESTAMP)")){p.setLong(1,u);p.setLong(2,q);return p.executeUpdate()>0;}}
 public void daily(long u,BigDecimal v)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("MERGE INTO portfolio_daily(user_id,as_of_day,total_value) KEY(user_id,as_of_day) VALUES(?,CURRENT_DATE,?)")){p.setLong(1,u);p.setBigDecimal(2,v);p.executeUpdate();}}
 public List<String> userBadgeCodes(long u)throws SQLException{List<String> r=new ArrayList<>();try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("SELECT badge_code FROM user_badges WHERE user_id=? ORDER BY earned_at")){p.setLong(1,u);try(ResultSet s=p.executeQuery()){while(s.next())r.add(s.getString(1));}}return r;}
 public List<Badge> allBadges()throws SQLException{List<Badge> r=new ArrayList<>();try(Statement st=DbConnectionManager.getConnection().createStatement();ResultSet s=st.executeQuery("SELECT * FROM badges ORDER BY code")){while(s.next()){Badge b=new Badge();b.setCode(s.getString("code"));b.setName(s.getString("name"));b.setDescription(s.getString("description"));r.add(b);}}return r;}
 public boolean questComplete(long u,long qid)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("SELECT status FROM user_quests WHERE user_id=? AND quest_id=?")){p.setLong(1,u);p.setLong(2,qid);try(ResultSet s=p.executeQuery()){return s.next()&&"COMPLETE".equals(s.getString(1));}}}
 public boolean questCompleteByCode(long u,String code)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("SELECT uq.status FROM user_quests uq JOIN quests q ON uq.quest_id=q.id WHERE uq.user_id=? AND q.code=?")){p.setLong(1,u);p.setString(2,code);try(ResultSet s=p.executeQuery()){return s.next()&&"COMPLETE".equals(s.getString(1));}}}
 public boolean hasBadge(long u,String code)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("SELECT 1 FROM user_badges WHERE user_id=? AND badge_code=?")){p.setLong(1,u);p.setString(2,code);try(ResultSet s=p.executeQuery()){return s.next();}}}
 public boolean hasXpReason(long u,String reason)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("SELECT 1 FROM xp_events WHERE user_id=? AND reason=?")){p.setLong(1,u);p.setString(2,reason);try(ResultSet s=p.executeQuery()){return s.next();}}}
 public boolean hasXpReasonPrefix(long u,String prefix)throws SQLException{try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement("SELECT 1 FROM xp_events WHERE user_id=? AND reason LIKE ?")){p.setLong(1,u);p.setString(2,prefix+"%");try(ResultSet s=p.executeQuery()){return s.next();}}}
 public java.util.List<String> xpReasonsWithPrefix(long u,String prefix)throws SQLException{
  java.util.List<String> out=new java.util.ArrayList<>();
  try(PreparedStatement p=DbConnectionManager.getConnection().prepareStatement(
          "SELECT DISTINCT reason FROM xp_events WHERE user_id=? AND reason LIKE ?")){
   p.setLong(1,u);p.setString(2,prefix+"%");
   try(ResultSet s=p.executeQuery()){while(s.next())out.add(s.getString(1));}
  }
  return out;
 }
}
