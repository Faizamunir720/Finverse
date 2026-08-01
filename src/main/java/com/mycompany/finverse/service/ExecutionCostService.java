package com.mycompany.finverse.service;
import com.mycompany.finverse.model.Stock; import java.math.*;
public final class ExecutionCostService {
 private ExecutionCostService(){}
 public static BigDecimal commission(BigDecimal value){return value.multiply(new BigDecimal("0.001")).max(BigDecimal.ONE).setScale(2,RoundingMode.HALF_UP);}
 public static BigDecimal buyPrice(Stock stock){return stock.buyPrice();} public static BigDecimal sellPrice(Stock stock){return stock.sellPrice();}
}
