package com.mycompany.f1_oop_project;

import java.io.File;

/**
 * Handles persistence for Stock objects.
 */
public class StockHandler extends FileHandler<Stock> {
    private static final String FILENAME = System.getProperty("user.dir")
            + File.separator + "data" + File.separator + "stocks.dat";

    public StockHandler() {
        super(FILENAME);
    }
}
