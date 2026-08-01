package com.mycompany.finverse.model;

/** In-memory current session while the desktop app runs. */
public final class Session {
    private static Person currentUser;

    private Session() {}

    public static void setCurrentUser(Person user) { currentUser = user; }
    public static Person getCurrentUser() { return currentUser; }
    public static void clear() { currentUser = null; }
    public static boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == Role.ADMIN;
    }
    public static boolean isTrader() {
        return currentUser != null && currentUser.getRole() == Role.TRADER;
    }
}
