package com.example.servicea.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import jakarta.annotation.PostConstruct;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;

@Service
public class TestService {

    @Autowired
    private RestTemplate restTemplate;


    @Autowired
    private RetryRegistry retryRegistry;

    private final WebClient webClient;

    public TestService(WebClient webClient) {
        this.webClient = webClient;
    }

    @Retry(name = "demo")
    @CircuitBreaker(name = "demo", fallbackMethod = "fallbackMethodcircuitBreak")
    @RateLimiter(name = "demo", fallbackMethod = "fallbackMethodRateLimit")
    public String getEmployeesRtry() {
        System.out.println("Calling getEmployees() in Retry");
        restTemplate.getForObject("http://localhost:8080/employees", Object.class);
        return "res";
    }

    @CircuitBreaker(name = "demo", fallbackMethod = "fallbackMethod")
    public Mono<String> getEmployees() {
        System.out.println("Calling getEmployees() in TestService");
        Mono<String> res = webClient.get()
                .uri("/employees")
                .retrieve()
                .bodyToMono(String.class)
                .retry(3);
/*
                 .retryWhen(Retry.backoff(3, Duration.ofSeconds(2)) // Max 3 retries, initial delay 2s
                .jitter(0.5) // Adds randomness to delay
                .filter(throwable -> throwable instanceof MySpecificRetryableException)); // Only retry for specific exceptions
*/

        return res;
    }

    public Mono<String> fallbackMethod(Throwable e) {
        return Mono.just("Failed Service Circuit Breaker!");
    }

    public String fallbackMethodRateLimit(Throwable e) {
        System.out.println("fallbackMethodRateLimit due to: " + e.getMessage());
        return "fall back fallbackMethodRateLimit";
    }

    public String fallbackMethodcircuitBreak(Throwable e) {
        System.out.println("Retrying due to: " + e.getMessage());
        return "fall back Circuit Breaker";
    }

//    @PostConstruct
//    public void postConstruct() {
//        io.github.resilience4j.retry.Retry.EventPublisher eventPublisher = retryRegistry.retry("demo").getEventPublisher();
//
//        eventPublisher.onEvent(event -> System.out.println("Simple Retry - On Event. Event Details: " + event));
//        eventPublisher.onError(event -> System.out.println("Simple Retry - On Error. Event Details: " + event));
//        eventPublisher.onRetry(event -> System.out.println("Simple Retry - On Retry. Event Details: " + event));
//        eventPublisher.onSuccess(event -> System.out.println("Simple Retry - On Success. Event Details: " + event));
//        eventPublisher.onIgnoredError(event -> System.out.println("Simple Retry - On Ignored Error. Event Details: " + event));
//    }


}