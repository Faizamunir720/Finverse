package com.mycompany.f1_oop_project;

import java.io.File;

/**
 * Handles persistence for UserAccountInfo objects.
 */
public class UserHandler extends FileHandler<UserAccountInfo> {
    private static final String FILENAME = System.getProperty("user.dir")
            + File.separator + "data" + File.separator + "users.dat";

    public UserHandler() {
        super(FILENAME);
    }
}
