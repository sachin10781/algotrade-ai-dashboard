

package com.algotrade.controller;

import com.algotrade.angelone.AngelOneService;
import com.fasterxml.jackson.databind.JsonNode;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/angelone")
@CrossOrigin(origins = "*")
public class AngelOneController {

    private static final Logger log =
        LoggerFactory.getLogger(AngelOneController.class);

    private final AngelOneService angelOneService;

    public AngelOneController(AngelOneService angelOneService) {
        this.angelOneService = angelOneService;
    }

    // ---------------- CONNECT ----------------

    @PostMapping("/connect")
    public ResponseEntity<Map<String, Object>> connect() {

        try {
            boolean connected = angelOneService.authenticate();

            return ResponseEntity.ok(Map.of(
                "connected", connected,
                "message", "Angel One connected successfully."
            ));

        } catch (Exception e) {

            log.error("Angel One authentication failed", e);

            return ResponseEntity.status(502).body(Map.of(
                "connected", false,
                "message",
                "Angel One authentication failed. Check backend logs."
            ));
        }
    }

    // ---------------- STATUS ----------------

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {

        boolean connected = angelOneService.isAuthenticated();

        return ResponseEntity.ok(Map.of(
            "connected", connected,
            "message", connected
                ? "Angel One session active."
                : "Angel One is not connected."
        ));
    }

    // ---------------- LIVE INDEX QUOTES ----------------

    @GetMapping("/quotes")
    public ResponseEntity<?> getQuotes() {

        try {

            JsonNode quotes = angelOneService.getIndexQuotes();

            return ResponseEntity.ok(quotes);

        } catch (Exception e) {

            log.error("Unable to fetch Angel One live quotes", e);

            return ResponseEntity.status(502).body(Map.of(
                "success", false,
                "message", "Unable to fetch live market quotes."
            ));
        }
    }

    // ---------------- HISTORICAL CANDLES ----------------

    @GetMapping("/candles")
    public ResponseEntity<?> getCandles(
            @RequestParam String symbolToken,
            @RequestParam String interval,
            @RequestParam String fromDate,
            @RequestParam String toDate) {

        try {

            JsonNode candles = angelOneService.getCandles(
                symbolToken,
                interval,
                fromDate,
                toDate
            );

            return ResponseEntity.ok(candles);

        } catch (Exception e) {

            log.error("Unable to fetch Angel One historical candles", e);

            return ResponseEntity.status(502).body(Map.of(
                "success", false,
                "message", "Unable to fetch historical candle data."
            ));
        }
    }
}
