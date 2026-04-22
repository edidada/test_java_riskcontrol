package com.riskcontrol.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.riskcontrol")
@EnableAsync
@EnableScheduling
public class RiskControlApplication {

    private static final Logger log = LoggerFactory.getLogger(RiskControlApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(RiskControlApplication.class, args);
        log.info("Industrial Risk Control System started successfully");
    }
}
