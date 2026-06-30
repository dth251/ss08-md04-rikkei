package com.example.appointmentservice.service;

import com.example.appointmentservice.dto.ApiResponseError;
import com.example.appointmentservice.dto.AppointmentRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);

    @Autowired
    private RestTemplate restTemplate;

    // Self-inject proxy with @Lazy to ensure AOP works for internal calls
    @Autowired
    @Lazy
    private AppointmentService self;

    private static final String DOCTOR_SERVICE_URL = "http://localhost:8082/doctors/check-duty";

    public Object createAppointment(AppointmentRequest request) {
        logger.info("Processing appointment booking for patient: {}", request.getPatientName());

        // Invoke through the self proxy to enable CircuitBreaker aspect interceptor
        Object doctorStatus = self.checkDoctorDuty();

        if (doctorStatus instanceof ApiResponseError) {
            return doctorStatus;
        }

        // Normal flow
        Map<String, Object> appointment = new HashMap<>();
        appointment.put("status", "SUCCESS");
        appointment.put("message", "Appointment booked successfully.");
        appointment.put("patientName", request.getPatientName());
        appointment.put("doctorId", request.getDoctorId());
        appointment.put("reason", request.getReason());
        appointment.put("doctorStatus", doctorStatus);

        return appointment;
    }

    @CircuitBreaker(name = "doctorServiceCB", fallbackMethod = "getDoctorFallback")
    @Retry(name = "patientRetry")
    public Object checkDoctorDuty() {
        logger.info("Calling Doctor-Service to check duty schedule...");
        return restTemplate.getForObject(DOCTOR_SERVICE_URL, Map.class);
    }

    public ApiResponseError getDoctorFallback(Exception e) {
        logger.warn("Circuit Breaker triggered fallback due to Doctor-Service error: {}", e.getMessage());
        return new ApiResponseError(
            "Hiện tại không thể kiểm tra thông tin bác sĩ, vui lòng thử lại sau vài giây",
            503,
            "Doctor Service Error",
            LocalDateTime.now().toString()
        );
    }
}
