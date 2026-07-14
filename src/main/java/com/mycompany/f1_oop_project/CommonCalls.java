package com.mycompany.f1_oop_project;

/**
 * Shared static handlers and menus used across the application.
 */
public class CommonCalls {
    public static final UserHandler userHandler = new UserHandler();
    public static final AdminHandler adminHandler = new AdminHandler();
    public static final StockHandler stockHandler = new StockHandler();
    public static final UserMenu userMenu = new UserMenu();
    public static final AdminMenu adminMenu = new AdminMenu();

    public CommonCalls() {
    }
}
