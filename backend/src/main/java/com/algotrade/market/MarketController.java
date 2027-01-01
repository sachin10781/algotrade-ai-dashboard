
package com.algotrade.market;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/market")
public class MarketController {

    @GetMapping("/snapshot")
    public Map<String, Object> getMarketSnapshot() {
        return Map.of(
            "symbol", "NIFTY 50",
            "price", 25000.00,
            "change", 0.0,
            "status", "SIMULATED",
            "message", "Demo market data only"
        );
    }
}
