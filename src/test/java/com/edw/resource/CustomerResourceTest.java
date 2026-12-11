package com.edw.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.greaterThan;

@QuarkusTest
public class CustomerResourceTest {

    @Test
    public void testCustomerCrud() {
        // List all
        given()
                    .log().all()
                .when().get("/customers")
                .then()
                    .log().all()
                .statusCode(200)
                .body("size()", is(2));

        // Create
        Integer id = given()
                    .log().all()
                .contentType(ContentType.JSON)
                .body("{\"customerName\": \"New Customer\"}")
                .when().post("/customers")
                .then()
                    .log().all()
                .statusCode(201)
                .extract().as(Integer.class);

        // Get by ID
        given()
                    .log().all()
                .when().get("/customers/" + id)
                .then()
                    .log().all()
                .statusCode(200)
                .body("customerName", is("New Customer"));

        // Update
        given()
                    .log().all()
                .contentType(ContentType.JSON)
                .body("{\"customerName\": \"Updated Customer\"}")
                .when().put("/customers/" + id)
                .then()
                    .log().all()
                .statusCode(200);

        // Verify update
        given()
                    .log().all()
                .when().get("/customers/" + id)
                .then()
                    .log().all()
                .statusCode(200)
                .body("customerName", is("Updated Customer"));

        // Delete
        given()
                    .log().all()
                .when().delete("/customers/" + id)
                .then()
                    .log().all()
                .statusCode(204);

        // Verify delete
        given()
                    .log().all()
                .when().get("/customers")
                .then()
                    .log().all()
                .statusCode(200)
                .body("size()", is(2));
    }
}
