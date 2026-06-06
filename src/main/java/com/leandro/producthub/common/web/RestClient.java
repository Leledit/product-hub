package com.leandro.producthub.common.web;

import com.leandro.producthub.common.exception.HttpRequestException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class RestClient {

    private final WebClient webClient;

    public RestClient(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    public <T> T getEntity(String url, Class<T> responseType, HttpHeaders headers) {
        return webClient
                .method(HttpMethod.GET)
                .uri(url)
                .headers(h -> h.addAll(headers))
                .exchangeToMono(response -> {
                    if (!response.statusCode().isSameCodeAs(HttpStatus.OK)) {
                        return throwHttpRequestException(response, url);
                    }
                    return response.bodyToMono(responseType);
                })
                .block();
    }

    private <T> Mono<T> throwHttpRequestException(ClientResponse response, String url) {
        HttpStatusCode statusCode = response.statusCode();
        return response.bodyToMono(String.class)
                .defaultIfEmpty("")
                .flatMap(responseText -> {
                    log.error("HTTP request failed. status={}, url={}, body={}", statusCode, url, responseText);
                    return Mono.error(new HttpRequestException(
                            statusCode,
                            String.format("Got %s status. [url=%s]", statusCode, url),
                            responseText
                    ));
                });
    }
}