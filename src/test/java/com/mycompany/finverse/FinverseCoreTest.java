package com.mycompany.finverse;

import com.mycompany.finverse.dao.UserDao;
import com.mycompany.finverse.model.Role;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.AuthService;
import com.mycompany.finverse.service.RiskAnalyticsService;
import com.mycompany.finverse.service.TradingService;
import com.mycompany.finverse.util.DbConnectionManager;
import com.mycompany.finverse.util.PasswordUtil;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FinverseCoreTest {

    @BeforeAll
    static void initDb() {
        // Use file DB under data/ — tests share schema; unique emails avoid collisions
        DbConnectionManager.initialize();
    }

    @Test
    void passwordHashRoundTrip() {
        String hash = PasswordUtil.hash("secret123");
        assertTrue(PasswordUtil.matches("secret123", hash));
        assertFalse(PasswordUtil.matches("wrong", hash));
    }

    @Test
    void depositWithdrawAndInsufficientFunds() throws Exception {
        AuthService auth = new AuthService();
        TradingService trading = new TradingService();
        String email = "trader_" + System.nanoTime() + "@test.com";
        Trader t = (Trader) auth.signup("Test", email, "pass", Role.TRADER, new BigDecimal("1000"));

        trading.deposit(t, new BigDecimal("100"));
        assertEquals(0, t.getBalance().compareTo(new BigDecimal("1100.00")));

        trading.withdraw(t, new BigDecimal("50"));
        assertEquals(0, t.getBalance().compareTo(new BigDecimal("1050.00")));

        assertThrows(Exception.class, () -> trading.withdraw(t, new BigDecimal("99999")));
    }

    @Test
    void buySellStockAndConcentration() throws Exception {
        AuthService auth = new AuthService();
        TradingService trading = new TradingService();
        RiskAnalyticsService risk = new RiskAnalyticsService();

        trading.addStock("TEST" + (System.nanoTime() % 10000), "Test Co", new BigDecimal("10"));
        // use last added — find by listing
        var stocks = trading.allStocks();
        String symbol = stocks.get(stocks.size() - 1).getSymbol();

        String email = "buyer_" + System.nanoTime() + "@test.com";
        Trader t = (Trader) auth.signup("Buyer", email, "pass", Role.TRADER, new BigDecimal("1000"));
        trading.buyStock(t, symbol, 50);
        assertFalse(trading.holdings(t.getId()).isEmpty());
        double conc = risk.getConcentrationRisk(t);
        assertTrue(conc > 0);

        trading.sellStock(t, symbol, 20);
        assertEquals(30, trading.holdings(t.getId()).get(0).getQuantity());
    }

    @Test
    void userDaoFindsByEmail() throws Exception {
        AuthService auth = new AuthService();
        String email = "admin_" + System.nanoTime() + "@test.com";
        auth.signup("Admin", email, "pass", Role.ADMIN, BigDecimal.ZERO);
        assertTrue(new UserDao().findByEmail(email).isPresent());
    }
}
