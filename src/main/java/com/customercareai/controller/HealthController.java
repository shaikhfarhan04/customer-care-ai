package com.customercareai.controller;

import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class HealthController {
    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of("application", "CustomerCare AI", "status", "UP", "time", Instant.now().toString());
    }
}
