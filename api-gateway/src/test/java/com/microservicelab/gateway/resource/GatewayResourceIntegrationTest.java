package com.microservicelab.gateway.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.Test;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

import com.microservicelab.gateway.test.WireMockBackendsResource;

@QuarkusTest
@QuarkusTestResource(WireMockBackendsResource.class)
class GatewayResourceIntegrationTest {

    @Test
    void listaProductos_reenviaBodyYStatusDeProductService() {
        given().when().get("/api/products")
                .then().statusCode(200)
                .body("[0].name", is("Mouse"));
    }

    @Test
    void productoNoExiste_reenviaEl404DeProductService() {
        given().when().get("/api/products/404")
                .then().statusCode(404);
    }

    @Test
    void eliminarProducto_reenviaEl204DeProductService() {
        given().when().delete("/api/products/1")
                .then().statusCode(204);
    }

    @Test
    void crearPedido_reenviaBodyYStatusDeOrderService() {
        String body = """
                {"productId":1,"quantity":1}
                """;
        given().contentType(ContentType.JSON).body(body)
                .when().post("/api/orders")
                .then().statusCode(201)
                .body("status", is("CONFIRMED"));
    }
}
