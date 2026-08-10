package com.microservicelab.product.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

/**
 * Integration test: flujo HTTP completo contra Postgres real (Dev Services
 * levanta un contenedor descartable). Mismo enfoque que el módulo practice
 * de EP-JAVA-SASF-002.
 */
@QuarkusTest
class ProductResourceIntegrationTest {

    @Test
    void flujoCrudCompleto() {
        String createBody = """
                {"name":"Teclado","description":"Mecánico","price":49.90,"stock":10}
                """;

        int id = given().contentType(ContentType.JSON).body(createBody)
                .when().post("/products")
                .then().statusCode(201).body("name", is("Teclado")).body("stock", is(10))
                .extract().path("id");

        given().when().get("/products/" + id)
                .then().statusCode(200).body("stock", is(10));

        given().when().get("/products")
                .then().statusCode(200).body("size()", greaterThanOrEqualTo(1));

        String updateBody = """
                {"name":"Teclado Pro","description":"Mecánico RGB","price":59.90,"stock":8}
                """;
        given().contentType(ContentType.JSON).body(updateBody)
                .when().put("/products/" + id)
                .then().statusCode(200).body("name", is("Teclado Pro"));

        given().when().delete("/products/" + id)
                .then().statusCode(204);

        // soft delete: el producto queda inactivo, no aparece más como activo
        given().when().get("/products/" + id)
                .then().statusCode(404);
    }

    @Test
    void reservarStock_esIdempotente() {
        String createBody = """
                {"name":"Mouse","description":"óptico","price":15.00,"stock":5}
                """;
        int id = given().contentType(ContentType.JSON).body(createBody)
                .when().post("/products")
                .then().statusCode(201).extract().path("id");

        String reserveBody = """
                {"orderId":1001,"quantity":3}
                """;

        given().contentType(ContentType.JSON).body(reserveBody)
                .when().post("/products/" + id + "/reservations")
                .then().statusCode(201).body("quantity", is(3));

        given().when().get("/products/" + id).then().body("stock", is(2));

        // mismo orderId reintentado: no se vuelve a descontar stock
        given().contentType(ContentType.JSON).body(reserveBody)
                .when().post("/products/" + id + "/reservations")
                .then().statusCode(201).body("quantity", is(3));

        given().when().get("/products/" + id).then().body("stock", is(2));
    }

    @Test
    void reservarStock_devuelveConflict_cuandoStockInsuficiente() {
        String createBody = """
                {"name":"Monitor","description":"27 pulgadas","price":300.00,"stock":1}
                """;
        int id = given().contentType(ContentType.JSON).body(createBody)
                .when().post("/products")
                .then().statusCode(201).extract().path("id");

        String reserveBody = """
                {"orderId":2002,"quantity":10}
                """;

        given().contentType(ContentType.JSON).body(reserveBody)
                .when().post("/products/" + id + "/reservations")
                .then().statusCode(409);
    }
}
