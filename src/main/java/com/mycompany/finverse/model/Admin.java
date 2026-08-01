package com.mycompany.finverse.model;

/** Market admin account. */
public class Admin extends Person {
    public Admin() {
        setRole(Role.ADMIN);
    }

    public Admin(String name, String email, String passwordHash) {
        super(name, email, passwordHash, Role.ADMIN);
    }
}
