package com.ressilent.gateway.filter;

import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AccessLogFilter implements GlobalFilter, Ordered {
    private static final Logger log = LoggerFactory.getLogger(AccessLogFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startNanos = System.nanoTime();

        return chain.filter(exchange)
                .doFinally(signalType -> {
                    Duration latency = Duration.ofNanos(System.nanoTime() - startNanos);
                    String correlationId = String.valueOf(
                            exchange.getAttributeOrDefault(CorrelationIdFilter.CORRELATION_ID_HEADER, "n/a"));

                    log.info(
                            "gateway_access method={} path={} status={} latency_ms={} routeId={} correlationId={}",
                            exchange.getRequest().getMethod(),
                            exchange.getRequest().getPath(),
                            exchange.getResponse().getStatusCode(),
                            latency.toMillis(),
                            String.valueOf(exchange.getAttributeOrDefault(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR, "unknown")),
                            correlationId);
                });
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 10;
    }
}
