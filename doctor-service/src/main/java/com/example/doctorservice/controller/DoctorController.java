package com.example.doctorservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/doctors")
public class DoctorController {

    @GetMapping("/check-duty")
    public Map<String, Object> checkDuty() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "Available");
        response.put("message", "Doctor is on duty.");
        return response;
    }

    @GetMapping("/search")
    public Map<String, Object> searchDoctors(@org.springframework.web.bind.annotation.RequestParam String name) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("data", "Found doctor: " + name);
        return response;
    }
}
