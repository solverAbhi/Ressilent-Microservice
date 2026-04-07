package com.ressilent.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cloud.gateway.filter.factory.SpringCloudCircuitBreakerFilterFactory;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

@Configuration
public class RouteConfig {

    @Bean
    @ConditionalOnBean(SpringCloudCircuitBreakerFilterFactory.class)
    public RouteLocator gatewayRoutesWithResilience(
            RouteLocatorBuilder builder,
            @Value("${services.payment.uri:http://localhost:8081}") String paymentUri,
            @Value("${services.user.uri:http://localhost:8082}") String userUri,
            @Value("${services.order.uri:http://localhost:8083}") String orderUri) {
        return builder.routes()
                .route("payment-route", route -> route.path("/api/payment/**")
                        .and()
                        .method(HttpMethod.GET, HttpMethod.POST)
                        .filters(filter -> filter
                                .stripPrefix(1)
                                .circuitBreaker(cb -> cb.setName("paymentCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/payment"))
                                .retry(retry -> retry.setRetries(2)
                                        .setMethods(HttpMethod.GET)
                                        .setBackoff(java.time.Duration.ofMillis(200),
                                                java.time.Duration.ofSeconds(2), 2, true)))
                        .uri(paymentUri))
                .route("user-route", route -> route.path("/api/user/**")
                        .filters(filter -> filter
                                .stripPrefix(1)
                                .circuitBreaker(cb -> cb.setName("userCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/user")))
                        .uri(userUri))
                .route("order-route", route -> route.path("/api/order/**")
                        .filters(filter -> filter
                                .stripPrefix(1)
                                .circuitBreaker(cb -> cb.setName("orderCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/order")))
                        .uri(orderUri))
                .build();
    }

    @Bean
    @ConditionalOnMissingBean(SpringCloudCircuitBreakerFilterFactory.class)
    public RouteLocator gatewayRoutesWithoutResilience(
            RouteLocatorBuilder builder,
            @Value("${services.payment.uri:http://localhost:8081}") String paymentUri,
            @Value("${services.user.uri:http://localhost:8082}") String userUri,
            @Value("${services.order.uri:http://localhost:8083}") String orderUri) {
        return builder.routes()
                .route("payment-route", route -> route.path("/api/payment/**")
                        .and()
                        .method(HttpMethod.GET, HttpMethod.POST)
                        .filters(filter -> filter.stripPrefix(1))
                        .uri(paymentUri))
                .route("user-route", route -> route.path("/api/user/**")
                        .filters(filter -> filter.stripPrefix(1))
                        .uri(userUri))
                .route("order-route", route -> route.path("/api/order/**")
                        .filters(filter -> filter.stripPrefix(1))
                        .uri(orderUri))
                .build();
    }
}
