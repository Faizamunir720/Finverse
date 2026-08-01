package com.mycompany.finverse.service;
import java.time.*;
import java.util.concurrent.*;
/** Simulated exchange clock: one real second advances one market minute. */
public final class MarketHoursService {
 private static final MarketHoursService INSTANCE=new MarketHoursService(); private final Instant started=Instant.now(); private final LocalDateTime opening=LocalDate.now().with(java.time.temporal.TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY)).atTime(9,30);
 private MarketHoursService(){}
 public static MarketHoursService getInstance(){return INSTANCE;}
 public LocalDateTime simulatedNow(){return opening.plusMinutes(Duration.between(started,Instant.now()).toSeconds());}
 public boolean isOpen(){LocalDateTime n=simulatedNow();return n.getDayOfWeek().getValue()<=5&&!n.toLocalTime().isBefore(LocalTime.of(9,30))&&n.toLocalTime().isBefore(LocalTime.of(16,0));}
 public String statusMessage(){return isOpen()?"Market open":"Market closed";}
 public void start(){/* construction starts the clock */} public void stop(){}
}
