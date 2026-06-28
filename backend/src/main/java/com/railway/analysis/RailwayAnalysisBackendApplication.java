package com.railway.analysis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.railway.analysis")
public class RailwayAnalysisBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(RailwayAnalysisBackendApplication.class, args);
    }

}