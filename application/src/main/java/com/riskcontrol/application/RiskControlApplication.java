package com.riskcontrol.application;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableAsync
@EnableScheduling
@ComponentScan(basePackages = "com.riskcontrol")
@Import({
    com.riskcontrol.application.config.DatabaseConfig.class,
    com.riskcontrol.application.config.WebConfig.class,
    com.riskcontrol.application.config.CorsConfig.class
})
public class RiskControlApplication {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("工业级风控系统启动成功！");
        System.out.println("========================================");
    }
}
