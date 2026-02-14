package org.acme.resource;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.acme.model.Product;
import org.acme.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

@QuarkusTest
class ProductResourceIT {

    @Inject
    ProductRepository productRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        productRepository.deleteAll();
    }

    @Test
    void testGetAll_Empty() {
        given()
                .when().get("/api/products")
                .then()
                .statusCode(200);
    }

    @Test
    @Transactional
    void testGetAll_WithProducts() {
        // Arrange
        productRepository.persist(new Product("PROD001", "Produto 1", new BigDecimal("100.00")));
        productRepository.persist(new Product("PROD002", "Produto 2", new BigDecimal("200.00")));

        // Act & Assert
        given()
                .when().get("/api/products")
                .then()
                .statusCode(200);
    }

    @Test
    void testCreate_Success() {
        // Arrange
        String requestBody = "{\"code\": \"PROD_NEW\", \"name\": \"Novo Produto\", \"price\": 150.00}";

        // Act & Assert
        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when().post("/api/products")
                .then()
                .statusCode(201)
                .body("code", equalTo("PROD_NEW"))
                .body("name", equalTo("Novo Produto"));
    }

    @Test
    @Transactional
    void testCreate_DuplicateCode() {
        // Arrange
        productRepository.persist(new Product("PROD001", "Produto Existente", new BigDecimal("100.00")));

        String requestBody = "{\"code\": \"PROD001\", \"name\": \"Outro Produto\", \"price\": 150.00}";

        // Act & Assert
        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when().post("/api/products")
                .then()
                .statusCode(409);
    }

    @Test
    void testCreate_InvalidPrice() {
        // Arrange
        String requestBody = "{\"code\": \"PROD_NEW\", \"name\": \"Produto\", \"price\": 0}";

        // Act & Assert
        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when().post("/api/products")
                .then()
                .statusCode(400);
    }

    @Test
    void testCreate_BlankName() {
        // Arrange
        String requestBody = "{\"code\": \"PROD_NEW\", \"name\": \"   \", \"price\": 100.00}";

        // Act & Assert
        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when().post("/api/products")
                .then()
                .statusCode(400);
    }

    @Test
    @Transactional
    void testUpdate_Success() {
        // Arrange
        Product product = new Product("PROD001", "Produto Original", new BigDecimal("100.00"));
        productRepository.persist(product);
        Long id = product.getId();

        String requestBody = "{\"code\": \"PROD001\", \"name\": \"Produto Atualizado\", \"price\": 150.00}";

        // Act & Assert
        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when().put("/api/products/" + id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Produto Atualizado"))
                .body("price", equalTo(150.00f));
    }

    @Test
    void testUpdate_NotFound() {
        // Arrange
        String requestBody = "{\"code\": \"PROD999\", \"name\": \"Produto\", \"price\": 100.00}";

        // Act & Assert
        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when().put("/api/products/999")
                .then()
                .statusCode(404);
    }

    @Test
    @Transactional
    void testDelete_Success() {
        // Arrange
        Product product = new Product("PROD001", "Produto a Deletar", new BigDecimal("100.00"));
        productRepository.persist(product);
        Long id = product.getId();

        // Act & Assert
        given()
                .when().delete("/api/products/" + id)
                .then()
                .statusCode(204);
    }

    @Test
    void testDelete_NotFound() {
        given()
                .when().delete("/api/products/999")
                .then()
                .statusCode(404);
    }
}
