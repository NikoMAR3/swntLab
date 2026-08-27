package com.ecologistics.carbontracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.ecologistics.carbontracker.config.EmissionIntensityProperties;

@SpringBootApplication
@EnableConfigurationProperties(EmissionIntensityProperties.class)
public class CarbonTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarbonTrackerApplication.class, args);
    }
}
