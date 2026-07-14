package com.mycompany.f1_oop_project;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.Objects;
import java.util.Random;

/**
 * Stock with live price simulation via multithreading (Runnable).
 */
public class Stock extends CommonCalls implements Runnable, Serializable, UniqueID {
    private static final long serialVersionUID = 4L;

    private String stockID;
    private String stockName;
    private double currentPrice;
    private transient Random random;
    private transient volatile boolean running;

    public Stock(String stockName, double initialPrice) {
        this.stockName = stockName;
        this.currentPrice = initialPrice;
        this.random = new Random();
        this.stockID = generateUniqueID();
    }

    public String getStockID() {
        return stockID;
    }

    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public String getStockName() {
        return stockName;
    }

    public synchronized double getCurrentPrice() {
        return currentPrice;
    }

    public void displayProgress() {
        System.out.println("Stock: " + stockName + " | Current Price: $"
                + String.format("%.2f", currentPrice));
    }

    public void startPriceUpdates() {
        if (random == null) {
            random = new Random();
        }
        running = true;
        Thread t = new Thread(this, "Stock-" + stockName);
        t.setDaemon(true);
        t.start();
    }

    public void stopPriceUpdates() {
        running = false;
    }

    @Override
    public String generateUniqueID() {
        String newID;
        do {
            newID = "STC" + ((int) (Math.random() * 10000));
        } while (stockHandler.getExistingIDs().contains(newID));
        return newID;
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(2000);
                synchronized (this) {
                    double change = (random.nextDouble() - 0.5) * 10;
                    currentPrice = Math.max(1, currentPrice + change);
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        random = new Random();
        running = false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Stock)) {
            return false;
        }
        Stock stock = (Stock) o;
        return Objects.equals(stockName, stock.stockName)
                || (stockID != null && stockID.equals(stock.stockID));
    }

    @Override
    public int hashCode() {
        return Objects.hash(stockName != null ? stockName.toLowerCase() : null);
    }
}
