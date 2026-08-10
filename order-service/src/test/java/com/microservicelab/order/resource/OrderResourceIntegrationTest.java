package com.microservicelab.order.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

import com.microservicelab.order.test.WireMockProductServiceResource;

/**
 * Integration test end-to-end: pega contra el ecosistema real de Quarkus
 * (BD vía Dev Services) y contra un WireMock que simula Product Service.
 * Los tests están ordenados porque el tercer caso agota el Circuit Breaker
 * a propósito, y no debe interferir con los casos anteriores.
 */
@QuarkusTest
@QuarkusTestResource(WireMockProductServiceResource.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OrderResourceIntegrationTest {

    @Test
    @Order(1)
    void creaPedido_quedaConfirmed_cuandoProductServiceResponde() {
        String body = """
                {"productId":1,"quantity":2}
                """;

        given().contentType(ContentType.JSON).body(body)
                .when().post("/orders")
                .then().statusCode(201)
                .body("status", is("CONFIRMED"))
                .body("totalPrice", is(19.98f));
    }

    @Test
    @Order(2)
    void pedidoDevuelveConflict_cuandoProductServiceRechazaPorStock() {
        String body = """
                {"productId":2,"quantity":1}
                """;

        given().contentType(ContentType.JSON).body(body)
                .when().post("/orders")
                .then().statusCode(409);
    }

    @Test
    @Order(3)
    void pedidoDevuelveServiceUnavailable_cuandoProductServiceNoResponde() {
        String body = """
                {"productId":3,"quantity":1}
                """;

        given().contentType(ContentType.JSON).body(body)
                .when().post("/orders")
                .then().statusCode(503);
    }
}
