package com.leandro.producthub.integration.job.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JobMessageConfig {

    public static final String EXCHANGE_NAME = "product-hub.service";
    public static final String QUEUE_NAME = "lproduct-hub.service.queue";;
    public static final String ROUTING_KEY = "product-hub.service.process";

    @Bean
    public Queue ProductHubProcessQueue() {
        return QueueBuilder.durable(QUEUE_NAME).build();
    }

    @Bean
    public DirectExchange ProductHubProcessExchange() {
        return new DirectExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Binding ProductHubProcessBinding(Queue productHubProcessQueue,
                                            DirectExchange productHubProcessExchange) {
        return BindingBuilder
                .bind(productHubProcessQueue)
                .to(productHubProcessExchange)
                .with(ROUTING_KEY);
    }
}