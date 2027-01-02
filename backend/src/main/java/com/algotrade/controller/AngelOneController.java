
package com.algotrade.controller;

import com.algotrade.angelone.AngelOneService;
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
                "message", "Angel One authentication failed. Check backend logs."
            ));
        }
    }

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
}
