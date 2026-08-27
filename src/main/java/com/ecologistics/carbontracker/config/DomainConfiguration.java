package com.ecologistics.carbontracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ecologistics.carbontracker.domain.TripEmissionCalculator;

@Configuration
public class DomainConfiguration {

    @Bean
    public TripEmissionCalculator tripEmissionCalculator() {
        return new TripEmissionCalculator();
    }
}
