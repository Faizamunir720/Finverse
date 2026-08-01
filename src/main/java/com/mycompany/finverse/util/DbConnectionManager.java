package com.mycompany.finverse.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Opens the embedded H2 database and ensures the Finverse schema exists.
 */
public final class DbConnectionManager {
    private static final Logger log = LoggerFactory.getLogger(DbConnectionManager.class);
    private static Connection connection;

    private DbConnectionManager() {}

    public static synchronized void initialize() {
        try {
            Files.createDirectories(Path.of("data"));
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(
                        ConfigLoader.dbUrl(), ConfigLoader.dbUser(), ConfigLoader.dbPassword());
                createSchema(connection);
                log.info("H2 database ready at {}", ConfigLoader.dbUrl());
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize database", e);
        }
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            initialize();
        }
        return connection;
    }

    public static synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                log.warn("Error closing DB connection", e);
            }
            connection = null;
        }
    }

    private static void createSchema(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                  id            IDENTITY PRIMARY KEY,
                  account_no    VARCHAR(16) UNIQUE NOT NULL,
                  name          VARCHAR(100) NOT NULL,
                  email         VARCHAR(150) UNIQUE NOT NULL,
                  password_hash VARCHAR(100) NOT NULL,
                  role          VARCHAR(10) NOT NULL,
                  balance       DECIMAL(15,2) NOT NULL DEFAULT 0,
                  xp INT DEFAULT 0, level INT DEFAULT 1,
                  idle_cash_rate DECIMAL(10,6) DEFAULT 0.0001,
                  checkin_streak INT DEFAULT 0, last_checkin_date DATE,
                  first_stop_loss BOOLEAN DEFAULT FALSE, stop_loss_fills INT DEFAULT 0,
                  distinct_div_stocks INT DEFAULT 0,
                  created_at    TIMESTAMP NOT NULL
                )
                """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS stocks (
                  id            IDENTITY PRIMARY KEY,
                  symbol        VARCHAR(10) UNIQUE NOT NULL,
                  name          VARCHAR(100) NOT NULL,
                  current_price DECIMAL(12,2) NOT NULL,
                  mode          VARCHAR(10) NOT NULL DEFAULT 'SIMULATED',
                  dividend_yield DECIMAL(10,6) DEFAULT 0, day_high DECIMAL(12,2),
                  day_low DECIMAL(12,2), pending_news_impact DECIMAL(10,6) DEFAULT 0
                )
                """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS holdings (
                  user_id       BIGINT NOT NULL REFERENCES users(id),
                  stock_id      BIGINT NOT NULL REFERENCES stocks(id),
                  quantity      INT NOT NULL,
                  avg_cost      DECIMAL(12,2) NOT NULL,
                  opened_at     TIMESTAMP, survived_ten_pct BOOLEAN DEFAULT FALSE,
                  PRIMARY KEY (user_id, stock_id)
                )
                """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                  id              IDENTITY PRIMARY KEY,
                  user_id         BIGINT NOT NULL REFERENCES users(id),
                  type            VARCHAR(12) NOT NULL,
                  stock_id        BIGINT,
                  quantity        INT,
                  amount          DECIMAL(15,2) NOT NULL,
                  balance_after   DECIMAL(15,2) NOT NULL,
                  created_at      TIMESTAMP NOT NULL
                )
                """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS options (
                  id            IDENTITY PRIMARY KEY,
                  user_id       BIGINT NOT NULL REFERENCES users(id),
                  stock_id      BIGINT NOT NULL REFERENCES stocks(id),
                  option_type   VARCHAR(4) NOT NULL,
                  strike_price  DECIMAL(12,2) NOT NULL,
                  contracts     INT NOT NULL,
                  premium_paid  DECIMAL(15,2) NOT NULL DEFAULT 0,
                  expiry_date   DATE NOT NULL,
                  settled       BOOLEAN NOT NULL DEFAULT FALSE,
                  payout        DECIMAL(15,2)
                )
                """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS portfolio_snapshots (
                  id            IDENTITY PRIMARY KEY,
                  user_id       BIGINT NOT NULL REFERENCES users(id),
                  total_value   DECIMAL(15,2) NOT NULL,
                  created_at    TIMESTAMP NOT NULL
                )
                """);
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS xp INT DEFAULT 0");
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS level INT DEFAULT 1");
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS idle_cash_rate DECIMAL(10,6) DEFAULT 0.0001");
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS checkin_streak INT DEFAULT 0");
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS last_checkin_date DATE");
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS first_stop_loss BOOLEAN DEFAULT FALSE");
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS stop_loss_fills INT DEFAULT 0");
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS distinct_div_stocks INT DEFAULT 0");
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS learner_unit INT DEFAULT 0");
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS onboarding_done BOOLEAN DEFAULT FALSE");
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS daily_goal_min INT DEFAULT 5");
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS learn_goal VARCHAR(40) DEFAULT 'curious'");
            st.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS learn_fear VARCHAR(40) DEFAULT 'jargon'");
            st.execute("ALTER TABLE stocks ADD COLUMN IF NOT EXISTS dividend_yield DECIMAL(10,6) DEFAULT 0");
            st.execute("ALTER TABLE stocks ADD COLUMN IF NOT EXISTS day_high DECIMAL(12,2)");
            st.execute("ALTER TABLE stocks ADD COLUMN IF NOT EXISTS day_low DECIMAL(12,2)");
            st.execute("ALTER TABLE stocks ADD COLUMN IF NOT EXISTS pending_news_impact DECIMAL(10,6) DEFAULT 0");
            st.execute("ALTER TABLE holdings ADD COLUMN IF NOT EXISTS opened_at TIMESTAMP");
            st.execute("ALTER TABLE holdings ADD COLUMN IF NOT EXISTS survived_ten_pct BOOLEAN DEFAULT FALSE");
            st.execute("CREATE TABLE IF NOT EXISTS orders (id IDENTITY PRIMARY KEY, user_id BIGINT NOT NULL REFERENCES users(id), stock_id BIGINT NOT NULL REFERENCES stocks(id), order_type VARCHAR(16) NOT NULL, target_price DECIMAL(12,2) NOT NULL, quantity INT NOT NULL, status VARCHAR(12) NOT NULL DEFAULT 'PENDING', created_at TIMESTAMP NOT NULL, filled_at TIMESTAMP)");
            st.execute("CREATE TABLE IF NOT EXISTS news_events (id IDENTITY PRIMARY KEY, stock_id BIGINT REFERENCES stocks(id), headline VARCHAR(500) NOT NULL, price_impact DECIMAL(10,6) NOT NULL, created_at TIMESTAMP NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS watchlist (user_id BIGINT NOT NULL REFERENCES users(id), stock_id BIGINT NOT NULL REFERENCES stocks(id), PRIMARY KEY(user_id, stock_id))");
            st.execute("CREATE TABLE IF NOT EXISTS xp_events (id IDENTITY PRIMARY KEY, user_id BIGINT NOT NULL REFERENCES users(id), amount INT NOT NULL, reason VARCHAR(200), created_at TIMESTAMP NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS badges (code VARCHAR(50) PRIMARY KEY, name VARCHAR(100) NOT NULL, description VARCHAR(500) NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS user_badges (user_id BIGINT NOT NULL REFERENCES users(id), badge_code VARCHAR(50) NOT NULL REFERENCES badges(code), earned_at TIMESTAMP NOT NULL, PRIMARY KEY(user_id, badge_code))");
            st.execute("CREATE TABLE IF NOT EXISTS quests (id IDENTITY PRIMARY KEY, code VARCHAR(50) UNIQUE NOT NULL, title VARCHAR(100) NOT NULL, description VARCHAR(500) NOT NULL, xp_reward INT NOT NULL, condition_type VARCHAR(50) NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS user_quests (user_id BIGINT NOT NULL REFERENCES users(id), quest_id BIGINT NOT NULL REFERENCES quests(id), status VARCHAR(12) NOT NULL DEFAULT 'ACTIVE', completed_at TIMESTAMP, PRIMARY KEY(user_id, quest_id))");
            st.execute("CREATE TABLE IF NOT EXISTS seasons (id IDENTITY PRIMARY KEY, started_at TIMESTAMP NOT NULL, ends_at TIMESTAMP NOT NULL, active BOOLEAN NOT NULL DEFAULT TRUE)");
            st.execute("CREATE TABLE IF NOT EXISTS season_leaderboard (season_id BIGINT NOT NULL REFERENCES seasons(id), user_id BIGINT NOT NULL, score DECIMAL(15,4) NOT NULL, discipline INT NOT NULL DEFAULT 0, PRIMARY KEY(season_id, user_id))");
            st.execute("CREATE TABLE IF NOT EXISTS portfolio_daily (user_id BIGINT NOT NULL REFERENCES users(id), as_of_day DATE NOT NULL, total_value DECIMAL(15,2) NOT NULL, PRIMARY KEY(user_id, as_of_day))");
        }
    }
}
