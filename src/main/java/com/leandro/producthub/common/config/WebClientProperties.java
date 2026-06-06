package com.leandro.producthub.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

import java.time.Duration;

@Data
@ConfigurationProperties(prefix = "app.webclient")
public class WebClientProperties {

    private Pool pool = new Pool();
    private Timeout timeout = new Timeout();
    private DataSize maxInMemorySize = DataSize.ofMegabytes(10);

    @Data
    public static class Pool {
        private int maxConnections = 200;
        private int pendingAcquireMaxCount = 500;
        private Duration pendingAcquireTimeout = Duration.ofSeconds(30);
        private Duration maxIdleTime = Duration.ofSeconds(60);
        private Duration maxLifeTime = Duration.ofMinutes(5);
        private Duration evictInBackground = Duration.ofSeconds(30);
    }

    @Data
    public static class Timeout {
        private Duration connect = Duration.ofSeconds(10);
        private Duration response = Duration.ofSeconds(30);
    }
}
