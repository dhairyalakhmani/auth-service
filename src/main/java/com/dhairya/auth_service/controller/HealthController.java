package com.dhairya.auth_service.controller;

import com.dhairya.auth_service.dto.HealthResponse;
import com.dhairya.auth_service.service.HealthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class HealthController {

    @Autowired
    private HealthService healthService;

    @GetMapping("/health")
    public HealthResponse healthCheck(){
        return healthService.getStatus();
    }

}
