package com.ressilent.gateway.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class GatewayIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void shouldExposeFallbackEndpointWithoutAuthentication() {
        webTestClient.get()
                .uri("/fallback/payment")
                .exchange()
                .expectStatus().isEqualTo(503)
                .expectHeader().exists("X-Correlation-Id")
                .expectBody()
                .jsonPath("$.service").isEqualTo("payment-service");
    }

    @Test
    void shouldRejectMissingTokenForProtectedApi() {
        webTestClient.get()
                .uri("/api/user/profile")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void shouldRejectInvalidPathPattern() {
        webTestClient.get()
                .uri("/api/payment/../etc")
                .exchange()
                .expectStatus().isBadRequest();
    }
}
