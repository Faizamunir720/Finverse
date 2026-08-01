package com.mycompany.finverse.observer;

import com.mycompany.finverse.model.Stock;

/** Observer for live stock price updates. */
public interface PriceObserver {
    void onPriceUpdate(Stock stock);
}
