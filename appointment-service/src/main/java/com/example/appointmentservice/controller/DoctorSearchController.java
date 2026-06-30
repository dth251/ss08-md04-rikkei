package com.example.appointmentservice.controller;

import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/doctors")
public class DoctorSearchController {

    @Autowired
    private RestTemplate restTemplate;

    private static final String DOCTOR_SERVICE_SEARCH_URL = "http://localhost:8082/doctors/search?name=";

    @GetMapping("/search")
    @RateLimiter(name = "searchDoctorLimit", fallbackMethod = "searchDoctorFallback")
    public ResponseEntity<?> searchDoctors(@RequestParam String name) {
        try {
            Object response = restTemplate.getForObject(DOCTOR_SERVICE_SEARCH_URL + name, Object.class);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> mockResponse = new HashMap<>();
            mockResponse.put("status", "SUCCESS");
            mockResponse.put("data", "Mock search result for name: " + name);
            return ResponseEntity.ok(mockResponse);
        }
    }

    public ResponseEntity<?> searchDoctorFallback(String name, RequestNotPermitted ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("data", "Bạn đã gửi quá 5 request mỗi 10 giây");
        response.put("message", "Error");
        response.put("status", 429);
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
    }
}
