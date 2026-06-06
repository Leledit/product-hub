package com.leandro.producthub.common.config;

import io.netty.channel.ChannelOption;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

@Configuration
@EnableConfigurationProperties(WebClientProperties.class)
public class WebClientConfig {

    @Bean
    public WebClient.Builder webClientBuilder(WebClientProperties properties) {

        WebClientProperties.Pool poolProps = properties.getPool();
        WebClientProperties.Timeout timeoutProps = properties.getTimeout();

        ConnectionProvider connectionProvider =
                ConnectionProvider.builder("connection-pool")
                        .maxConnections(poolProps.getMaxConnections())
                        .pendingAcquireMaxCount(poolProps.getPendingAcquireMaxCount())
                        .pendingAcquireTimeout(poolProps.getPendingAcquireTimeout())
                        .maxIdleTime(poolProps.getMaxIdleTime())
                        .maxLifeTime(poolProps.getMaxLifeTime())
                        .evictInBackground(poolProps.getEvictInBackground())
                        .build();

        HttpClient httpClient = HttpClient.create(connectionProvider)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, (int) timeoutProps.getConnect().toMillis())
                .responseTimeout(timeoutProps.getResponse())
                .keepAlive(true);

        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .codecs(configurer ->
                        configurer.defaultCodecs().maxInMemorySize((int) properties.getMaxInMemorySize().toBytes()));
    }
}

