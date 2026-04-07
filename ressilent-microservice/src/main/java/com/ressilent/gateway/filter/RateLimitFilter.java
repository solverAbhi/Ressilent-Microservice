package com.ressilent.gateway.filter;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class RateLimitFilter implements GlobalFilter, Ordered {

    private final ReactiveStringRedisTemplate redisTemplate;
    private final int maxRequestsPerMinute;

    public RateLimitFilter(
            ReactiveStringRedisTemplate redisTemplate,
            @Value("${gateway.ratelimit.max-requests-per-minute:1200}") int maxRequestsPerMinute) {
        this.redisTemplate = redisTemplate;
        this.maxRequestsPerMinute = maxRequestsPerMinute;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        if (!path.startsWith("/api/")) {
            return chain.filter(exchange);
        }

        String clientKey = exchange.getRequest().getHeaders().getFirst("X-Client-Id");
        if (clientKey == null || clientKey.isBlank()) {
            clientKey = exchange.getRequest().getRemoteAddress() != null
                    ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                    : "anonymous";
        }

        long currentMinute = Instant.now().getEpochSecond() / 60;
        String redisKey = "ratelimit:" + clientKey + ":" + currentMinute;

        return redisTemplate.opsForValue().increment(redisKey)
                .flatMap(count -> {
                    if (count == 1) {
                        return redisTemplate.expire(redisKey, java.time.Duration.ofMinutes(2))
                                .thenReturn(count);
                    }
                    return Mono.just(count);
                })
                .flatMap(count -> {
                    exchange.getResponse().getHeaders().set("X-RateLimit-Limit", String.valueOf(maxRequestsPerMinute));
                    exchange.getResponse().getHeaders().set("X-RateLimit-Remaining",
                            String.valueOf(Math.max(0, maxRequestsPerMinute - count)));
                    if (count > maxRequestsPerMinute) {
                        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                        byte[] body = "{\"message\":\"Rate limit exceeded\"}".getBytes(StandardCharsets.UTF_8);
                        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse()
                                .bufferFactory()
                                .wrap(body)));
                    }
                    return chain.filter(exchange);
                });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}
