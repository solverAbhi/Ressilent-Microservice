package com.ressilent.gateway.error;

public record FallbackResponse(
        String service,
        String message,
        String correlationId,
        String timestamp) {
}
