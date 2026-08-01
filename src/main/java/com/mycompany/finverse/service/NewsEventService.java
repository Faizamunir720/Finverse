package com.mycompany.finverse.service;
import com.mycompany.finverse.dao.*; import com.mycompany.finverse.model.*; import java.math.*; import java.util.*; import java.util.concurrent.*;
public class NewsEventService {
 private final StockDao stocks=new StockDao();private final NewsEventDao news=new NewsEventDao();private final Random random=new Random();private ScheduledExecutorService scheduler;
 public void start(){if(scheduler!=null)return;scheduler=Executors.newSingleThreadScheduledExecutor();scheduler.scheduleAtFixedRate(this::publish,2,3,TimeUnit.MINUTES);}public void stop(){if(scheduler!=null)scheduler.shutdownNow();}
 public void publish(){try{List<Stock> all=stocks.findAll();if(all.isEmpty())return;Stock s=all.get(random.nextInt(all.size()));BigDecimal impact=BigDecimal.valueOf((random.nextDouble()*.06)-.03).setScale(4,RoundingMode.HALF_UP);s.setPendingNewsImpact(impact);stocks.updateMarketFields(s);NewsEvent e=new NewsEvent();e.setStockId(s.getId());e.setHeadline(s.getSymbol()+(impact.signum()>=0?" reports upbeat market news":" faces market headwinds"));e.setPriceImpact(impact);news.insert(e);}catch(Exception ignored){}}
}
