
package com.algotrade.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/market")
public class MarketController {

    @GetMapping("/indices")
    public List<Map<String, Object>> getIndices() {

        return List.of(
            Map.of(
                "symbol", "NIFTY 50",
                "price", 25000,
                "change", 0.0,
                "status", "PAPER_DATA"
            ),
            Map.of(
                "symbol", "BANK NIFTY",
                "price", 52000,
                "change", 0.0,
                "status", "PAPER_DATA"
            ),
            Map.of(
                "symbol", "FINNIFTY",
                "price", 24000,
                "change", 0.0,
                "status", "PAPER_DATA"
            )
        );
    }
}
