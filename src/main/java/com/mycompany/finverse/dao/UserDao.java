package com.mycompany.finverse.dao;

import com.mycompany.finverse.model.Admin;
import com.mycompany.finverse.model.Person;
import com.mycompany.finverse.model.Role;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.util.DbConnectionManager;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UserDao {

    public Person create(Person person, BigDecimal startingBalance) throws SQLException {
        String accountNo = generateAccountNo();
        String sql = """
            INSERT INTO users (account_no, name, email, password_hash, role, balance, xp, level, idle_cash_rate,
              checkin_streak, last_checkin_date, first_stop_loss, stop_loss_fills, distinct_div_stocks,
              learner_unit, onboarding_done, daily_goal_min, learn_goal, learn_fear, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            BigDecimal bal = person.getRole() == Role.TRADER
                    ? (startingBalance != null ? startingBalance : BigDecimal.ZERO)
                    : BigDecimal.ZERO;
            ps.setString(1, accountNo);
            ps.setString(2, person.getName());
            ps.setString(3, person.getEmail().toLowerCase());
            ps.setString(4, person.getPasswordHash());
            ps.setString(5, person.getRole().name());
            ps.setBigDecimal(6, bal);
            Trader traderData = person instanceof Trader trader ? trader : null;
            ps.setInt(7, traderData == null ? 0 : traderData.getXp());
            ps.setInt(8, traderData == null ? 1 : traderData.getLevel());
            ps.setBigDecimal(9, traderData == null ? new BigDecimal("0.0001") : traderData.getIdleCashRate());
            ps.setInt(10, traderData == null ? 0 : traderData.getCheckinStreak());
            if (traderData == null || traderData.getLastCheckinDate() == null) ps.setNull(11, Types.DATE);
            else ps.setDate(11, Date.valueOf(traderData.getLastCheckinDate()));
            ps.setBoolean(12, traderData != null && traderData.isFirstStopLossPlaced());
            ps.setInt(13, traderData == null ? 0 : traderData.getStopLossFills());
            ps.setInt(14, traderData == null ? 0 : traderData.getDistinctDividendStocks());
            // New traders always start at unit 0 / onboarding not done — never inherit bad defaults
            ps.setInt(15, traderData == null ? 0 : traderData.getLearnerUnit());
            ps.setBoolean(16, traderData != null && traderData.isOnboardingDone());
            ps.setInt(17, traderData == null ? 5 : traderData.getDailyGoalMin());
            ps.setString(18, traderData == null ? "curious" : traderData.getLearnGoal());
            ps.setString(19, traderData == null ? "jargon" : traderData.getLearnFear());
            ps.setTimestamp(20, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    person.setId(keys.getLong(1));
                }
            }
            person.setAccountNo(accountNo);
            if (person instanceof Trader t) {
                t.setBalance(bal);
            }
            return person;
        }
    }

    public Optional<Person> findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Person> findById(long id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Person> findByAccountNo(String accountNo) throws SQLException {
        String sql = "SELECT * FROM users WHERE UPPER(account_no) = UPPER(?)";
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, accountNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Person> findAll() throws SQLException {
        List<Person> list = new ArrayList<>();
        try (Statement st = DbConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM users ORDER BY created_at DESC")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public List<Trader> findAllTraders() throws SQLException {
        List<Trader> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'TRADER' ORDER BY name";
        try (Statement st = DbConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add((Trader) map(rs));
            }
        }
        return list;
    }

    public void updateBalance(long userId, BigDecimal balance) throws SQLException {
        String sql = "UPDATE users SET balance = ? WHERE id = ?";
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setBigDecimal(1, balance);
            ps.setLong(2, userId);
            ps.executeUpdate();
        }
    }

    public void updateTraderProgress(Trader t) throws SQLException {
        String sql = "UPDATE users SET xp=?, level=?, idle_cash_rate=?, checkin_streak=?, last_checkin_date=?,"
                + " first_stop_loss=?, stop_loss_fills=?, distinct_div_stocks=?,"
                + " learner_unit=?, onboarding_done=?, daily_goal_min=?, learn_goal=?, learn_fear=? WHERE id=?";
        try (PreparedStatement ps = DbConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, t.getXp());
            ps.setInt(2, t.getLevel());
            ps.setBigDecimal(3, t.getIdleCashRate());
            ps.setInt(4, t.getCheckinStreak());
            if (t.getLastCheckinDate() == null) ps.setNull(5, Types.DATE);
            else ps.setDate(5, Date.valueOf(t.getLastCheckinDate()));
            ps.setBoolean(6, t.isFirstStopLossPlaced());
            ps.setInt(7, t.getStopLossFills());
            ps.setInt(8, t.getDistinctDividendStocks());
            ps.setInt(9, t.getLearnerUnit());
            ps.setBoolean(10, t.isOnboardingDone());
            ps.setInt(11, t.getDailyGoalMin());
            ps.setString(12, t.getLearnGoal());
            ps.setString(13, t.getLearnFear());
            ps.setLong(14, t.getId());
            ps.executeUpdate();
        }
    }

    public BigDecimal totalTraderCash() throws SQLException {
        try (Statement st = DbConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT COALESCE(SUM(balance),0) FROM users WHERE role='TRADER'")) {
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public void deleteAllDemoData() throws SQLException {
        Connection conn = DbConnectionManager.getConnection();
        try (Statement st = conn.createStatement()) {
            st.execute("DELETE FROM portfolio_snapshots");
            st.execute("DELETE FROM options");
            st.execute("DELETE FROM transactions");
            st.execute("DELETE FROM holdings");
            st.execute("DELETE FROM stocks");
            st.execute("DELETE FROM users");
        }
    }

    private Person map(ResultSet rs) throws SQLException {
        Role role = Role.valueOf(rs.getString("role"));
        Person p = role == Role.ADMIN ? new Admin() : new Trader();
        p.setId(rs.getLong("id"));
        p.setAccountNo(rs.getString("account_no"));
        p.setName(rs.getString("name"));
        p.setEmail(rs.getString("email"));
        p.setPasswordHash(rs.getString("password_hash"));
        p.setRole(role);
        p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        if (p instanceof Trader t) {
            t.setBalance(rs.getBigDecimal("balance"));
            t.setXp(rs.getInt("xp"));
            t.setLevel(rs.getInt("level"));
            t.setIdleCashRate(rs.getBigDecimal("idle_cash_rate"));
            t.setCheckinStreak(rs.getInt("checkin_streak"));
            Date checkin = rs.getDate("last_checkin_date");
            t.setLastCheckinDate(checkin == null ? null : checkin.toLocalDate());
            t.setFirstStopLossPlaced(rs.getBoolean("first_stop_loss"));
            t.setStopLossFills(rs.getInt("stop_loss_fills"));
            t.setDistinctDividendStocks(rs.getInt("distinct_div_stocks"));
            try {
                t.setLearnerUnit(rs.getInt("learner_unit"));
                t.setOnboardingDone(rs.getBoolean("onboarding_done"));
                t.setDailyGoalMin(rs.getInt("daily_goal_min"));
                String g = rs.getString("learn_goal");
                if (g != null) t.setLearnGoal(g);
                String f = rs.getString("learn_fear");
                if (f != null) t.setLearnFear(f);
            } catch (SQLException ignored) {
                // older DB mid-migration
            }
        }
        return p;
    }

    private String generateAccountNo() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
