package com.mycompany.finverse.service;

import com.mycompany.finverse.dao.UserDao;
import com.mycompany.finverse.exception.FinverseException;
import com.mycompany.finverse.model.Admin;
import com.mycompany.finverse.model.Person;
import com.mycompany.finverse.model.Role;
import com.mycompany.finverse.model.Session;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.util.PasswordUtil;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserDao userDao = new UserDao();

    public Person signup(String name, String email, String password, Role role, BigDecimal balance)
            throws FinverseException {
        validate(name, email, password);
        try {
            if (userDao.findByEmail(email).isPresent()) {
                throw new FinverseException("An account with this email already exists.");
            }
            String hash = PasswordUtil.hash(password);
            Person person = role == Role.ADMIN
                    ? new Admin(name.trim(), email.trim().toLowerCase(), hash)
                    : new Trader(name.trim(), email.trim().toLowerCase(), hash,
                        balance != null ? balance : BigDecimal.valueOf(10000));
            if (person instanceof Trader t) {
                t.setLearnerUnit(0);
                t.setOnboardingDone(false);
                t.setXp(0);
                t.setLevel(1);
                t.setCheckinStreak(0);
            }
            Person saved = userDao.create(person, balance);
            if (saved instanceof Trader t) {
                // Ensure DB row matches in-memory zeros (progress columns)
                userDao.updateTraderProgress(t);
            }
            Session.setCurrentUser(saved);
            log.info("Signup ok: {} ({})", saved.getEmail(), saved.getRole());
            return saved;
        } catch (SQLException e) {
            throw new FinverseException("Could not create account: " + e.getMessage(), e);
        }
    }

    public Person login(String email, String password) throws FinverseException {
        try {
            Optional<Person> found = userDao.findByEmail(email.trim());
            if (found.isEmpty() || !PasswordUtil.matches(password, found.get().getPasswordHash())) {
                throw new FinverseException("Invalid email or password.");
            }
            Session.setCurrentUser(found.get());
            log.info("Login ok: {}", email);
            return found.get();
        } catch (SQLException e) {
            throw new FinverseException("Login failed: " + e.getMessage(), e);
        }
    }

    public void logout() {
        Session.clear();
    }

    /**
     * Creates a single invite-only admin if missing. Not exposed on the signup form.
     * Does not log the admin in.
     */
    public void ensureSeedAdmin(String email, String name, String password) throws FinverseException {
        validate(name, email, password);
        try {
            if (userDao.findByEmail(email).isPresent()) {
                return;
            }
            String hash = PasswordUtil.hash(password);
            Admin admin = new Admin(name.trim(), email.trim().toLowerCase(), hash);
            userDao.create(admin, null);
            log.info("Seeded invite-only admin: {}", email);
        } catch (SQLException e) {
            throw new FinverseException("Could not seed admin: " + e.getMessage(), e);
        }
    }

    private void validate(String name, String email, String password) throws FinverseException {
        if (name == null || name.isBlank()) throw new FinverseException("Name is required.");
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new FinverseException("Enter a valid email address.");
        }
        if (password == null || password.length() < 4) {
            throw new FinverseException("Password must be at least 4 characters.");
        }
    }
}
