package com.microservicelab.order.test;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.configureFor;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;

import java.util.Map;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;

/**
 * Simula Product Service en los tests de Order Service. Se prueba la
 * comunicación entre microservicios sin levantar el ecosistema completo:
 * WireMock hace de doble del servicio downstream real.
 *
 * Cada productId de prueba tiene un comportamiento fijo:
 *  - 1: reserva siempre exitosa (201)
 *  - 2: rechazo de negocio por stock insuficiente (409, no reintentable)
 *  - 3: servicio caído (500 siempre) -> agota retries -> circuit breaker/fallback
 */
public class WireMockProductServiceResource implements QuarkusTestResourceLifecycleManager {

    private WireMockServer wireMockServer;

    @Override
    public Map<String, String> start() {
        wireMockServer = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMockServer.start();
        configureFor("localhost", wireMockServer.port());

        stubFor(post(urlPathMatching("/products/1/reservations"))
                .willReturn(aResponse().withStatus(201).withHeader("Content-Type", "application/json")
                        .withBody("{\"orderId\":1,\"productId\":1,\"quantity\":1,\"unitPrice\":9.99}")));

        stubFor(post(urlPathMatching("/products/2/reservations"))
                .willReturn(aResponse().withStatus(409).withHeader("Content-Type", "application/json")
                        .withBody("{\"title\":\"Conflict\",\"status\":409,\"error\":\"stock insuficiente\"}")));

        stubFor(post(urlPathMatching("/products/3/reservations"))
                .willReturn(aResponse().withStatus(500)));

        return Map.of("quarkus.rest-client.product-service.url", wireMockServer.baseUrl());
    }

    @Override
    public void stop() {
        if (wireMockServer != null) {
            wireMockServer.stop();
        }
    }
}
