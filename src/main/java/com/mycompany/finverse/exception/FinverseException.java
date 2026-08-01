package com.mycompany.finverse.exception;

public class FinverseException extends Exception {
    public FinverseException(String message) {
        super(message);
    }

    public FinverseException(String message, Throwable cause) {
        super(message, cause);
    }
}
