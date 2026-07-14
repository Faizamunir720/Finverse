package com.mycompany.f1_oop_project;

/**
 * Custom checked exception for domain errors (e.g. user not found).
 */
public class CustomException extends Exception {
    private final String message;

    public CustomException(String message) {
        super(message);
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
