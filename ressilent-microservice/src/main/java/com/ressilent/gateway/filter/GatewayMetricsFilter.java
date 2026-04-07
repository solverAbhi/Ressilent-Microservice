package com.ressilent.gateway.filter;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.time.Duration;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class GatewayMetricsFilter implements GlobalFilter, Ordered {
    private final MeterRegistry meterRegistry;

    public GatewayMetricsFilter(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long start = System.nanoTime();
        String path = exchange.getRequest().getPath().pathWithinApplication().value();
        String method = String.valueOf(exchange.getRequest().getMethod());

        return chain.filter(exchange)
                .doFinally(signalType -> {
                    String status = exchange.getResponse().getStatusCode() != null
                            ? String.valueOf(exchange.getResponse().getStatusCode().value())
                            : "500";
                    Timer.builder("gateway.request.latency")
                            .tag("path", sanitizePath(path))
                            .tag("method", method)
                            .tag("status", status)
                            .register(meterRegistry)
                            .record(Duration.ofNanos(System.nanoTime() - start));

                    if (status.startsWith("5")) {
                        Counter.builder("gateway.request.errors")
                                .tag("path", sanitizePath(path))
                                .tag("method", method)
                                .register(meterRegistry)
                                .increment();
                    }
                });
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 20;
    }

    private String sanitizePath(String path) {
        if (path == null || path.isBlank()) {
            return "unknown";
        }
        String[] segments = path.split("/");
        if (segments.length > 3) {
            return "/" + segments[1] + "/" + segments[2] + "/**";
        }
        return path;
    }
}
