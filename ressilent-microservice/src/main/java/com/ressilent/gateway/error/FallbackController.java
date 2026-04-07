package com.ressilent.gateway.error;

import com.ressilent.gateway.filter.CorrelationIdFilter;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController {

    @GetMapping(path = "/fallback/payment", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<FallbackResponse> paymentFallback(
            @RequestHeader(value = CorrelationIdFilter.CORRELATION_ID_HEADER, required = false) String correlationId) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new FallbackResponse("payment-service", "Temporarily unavailable", correlationId, Instant.now().toString()));
    }

    @GetMapping(path = "/fallback/user", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<FallbackResponse> userFallback(
            @RequestHeader(value = CorrelationIdFilter.CORRELATION_ID_HEADER, required = false) String correlationId) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new FallbackResponse("user-service", "Temporarily unavailable", correlationId, Instant.now().toString()));
    }

    @GetMapping(path = "/fallback/order", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<FallbackResponse> orderFallback(
            @RequestHeader(value = CorrelationIdFilter.CORRELATION_ID_HEADER, required = false) String correlationId) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new FallbackResponse("order-service", "Temporarily unavailable", correlationId, Instant.now().toString()));
    }
}
