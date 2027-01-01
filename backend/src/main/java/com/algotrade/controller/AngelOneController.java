package com.algotrade.controller;

import com.algotrade.angelone.AngelOneService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/angelone")
@CrossOrigin(origins = "*")
public class AngelOneController {

    private final AngelOneService angelOneService;

    public AngelOneController(AngelOneService angelOneService) {
        this.angelOneService = angelOneService;
    }

    @PostMapping("/connect")
    public ResponseEntity<Map<String, Object>> connect() {
        try {
            boolean connected = angelOneService.authenticate();

            return ResponseEntity.ok(
                Map.of(
                    "connected", connected,
                    "message", "Angel One connected successfully."
                )
            );

        } catch (Exception e) {
            return ResponseEntity.status(502).body(
                Map.of(
                    "connected", false,
                    "message", "Angel One connection failed. Check backend logs."
                )
            );
        }
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        return ResponseEntity.ok(
            Map.of(
                "connected", angelOneService.isAuthenticated(),
                "message", angelOneService.isAuthenticated()
                    ? "Angel One session active."
                    : "Angel One is not connected."
            )
        );
    }
}
