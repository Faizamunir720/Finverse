package com.mycompany.f1_oop_project;

import java.io.File;

/**
 * Handles persistence for Admin objects.
 */
public class AdminHandler extends FileHandler<Admin> {
    private static final String FILENAME = System.getProperty("user.dir")
            + File.separator + "data" + File.separator + "admins.dat";

    public AdminHandler() {
        super(FILENAME);
    }
}
