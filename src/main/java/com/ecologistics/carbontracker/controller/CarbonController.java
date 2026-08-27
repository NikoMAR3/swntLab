package com.ecologistics.carbontracker.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecologistics.carbontracker.dto.CarbonCalculationRequest;
import com.ecologistics.carbontracker.dto.CarbonCalculationResponse;
import com.ecologistics.carbontracker.service.CarbonCalculationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/trips")
public class CarbonController {

    private final CarbonCalculationService carbonCalculationService;

    public CarbonController(CarbonCalculationService carbonCalculationService) {
        this.carbonCalculationService = carbonCalculationService;
    }

    @PostMapping("/emissions")
    public ResponseEntity<CarbonCalculationResponse> calculateEmissions(
            @Valid @RequestBody CarbonCalculationRequest request) {
        CarbonCalculationResponse response = carbonCalculationService.calculate(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
