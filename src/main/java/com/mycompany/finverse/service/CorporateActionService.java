package com.mycompany.finverse.service;
import com.mycompany.finverse.dao.*; import com.mycompany.finverse.model.*; import java.math.*; import java.util.concurrent.*; import org.slf4j.*;
public class CorporateActionService {
 private final UserDao users=new UserDao(); private final HoldingDao holdings=new HoldingDao(); private final StockDao stocks=new StockDao(); private final TransactionDao tx=new TransactionDao(); private ScheduledExecutorService scheduler;
 public void start(){if(scheduler!=null)return;scheduler=Executors.newSingleThreadScheduledExecutor();scheduler.scheduleAtFixedRate(this::applyDaily,1,24,TimeUnit.HOURS);}
 public void stop(){if(scheduler!=null)scheduler.shutdownNow();}
 public void applyDaily(){try{for(Trader t:users.findAllTraders()){BigDecimal interest=t.getBalance().multiply(t.getIdleCashRate()).setScale(2,RoundingMode.HALF_UP);credit(t,interest,TransactionType.INTEREST,null,null);for(Holding h:holdings.findByUser(t.getId())){Stock s=stocks.findById(h.getStockId()).orElse(null);if(s==null)continue;BigDecimal d=s.getDividendYield().multiply(s.getCurrentPrice()).multiply(BigDecimal.valueOf(h.getQuantity())).divide(BigDecimal.valueOf(365),2,RoundingMode.HALF_UP);if(d.signum()>0)credit(t,d,TransactionType.DIVIDEND,s.getId(),h.getQuantity());}}}catch(Exception ignored){}}
 private void credit(Trader t,BigDecimal amount,TransactionType type,Long stock,Integer qty)throws Exception{if(amount.signum()<=0)return;t.setBalance(t.getBalance().add(amount));users.updateBalance(t.getId(),t.getBalance());Transaction x=new Transaction();x.setUserId(t.getId());x.setType(type);x.setStockId(stock);x.setQuantity(qty);x.setAmount(amount);x.setBalanceAfter(t.getBalance());tx.insert(x);}
}
