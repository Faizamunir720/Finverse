package com.mycompany.finverse.exception;

public class StockNotFoundException extends FinverseException {
    public StockNotFoundException(String message) {
        super(message);
    }
}
