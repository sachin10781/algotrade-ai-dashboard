package com.algotrade.market;
import java.time.Instant;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api")
public class MarketController {
 @GetMapping("/health") public Map<String,Object> health() {
  return Map.of("status","UP","service","algotrade-ai-backend","timestamp",Instant.now().toString());
 }
 @GetMapping("/market/snapshot") public Map<String,Object> snapshot() {
  return Map.of("symbol","NIFTY 50","price",24746.47,"changePercent",-1.32,
   "marketBias","BEARISH","feed","SIMULATED","timestamp",Instant.now().toString(),
   "disclaimer","Demo data only; not suitable for trading decisions.");
 }
}
