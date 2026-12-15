package com.dhairya.auth_service.service;

import com.dhairya.auth_service.dto.HealthResponse;
import org.springframework.stereotype.Service;

@Service
public class HealthService {
    public HealthResponse getStatus(){
        return new HealthResponse("OK", "Auth service is running...");
    }
}
