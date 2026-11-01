package com.riskcontrol.application.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Note 4: Redisson client used for the distributed lock in the decision orchestrator.
 * Reuses the existing spring.redis.* properties (host/port overridden by env in k8s).
 */
@Configuration
public class RedissonConfig {

    @Bean(destroyMethod = "shutdown")
    @ConditionalOnProperty(name = "spring.redis.enabled", havingValue = "true", matchIfMissing = true)
    public RedissonClient redissonClient(
            @Value("${spring.redis.host:localhost}") String host,
            @Value("${spring.redis.port:6379}") int port,
            @Value("${spring.redis.password:}") String password,
            @Value("${spring.redis.database:0}") int database) {
        Config config = new Config();
        String address = "redis://" + host + ":" + port;
        if (password != null && !password.trim().isEmpty()) {
            config.useSingleServer().setAddress(address).setPassword(password).setDatabase(database);
        } else {
            config.useSingleServer().setAddress(address).setDatabase(database);
        }
        return Redisson.create(config);
    }
}
