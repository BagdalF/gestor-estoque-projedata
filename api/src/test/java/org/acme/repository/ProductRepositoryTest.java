package org.acme.repository;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.acme.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class ProductRepositoryTest {

    @Inject
    ProductComponentRepository productComponentRepository;

    @Inject
    ProductRepository productRepository;

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        // Limpar banco de dados antes de cada teste
        productComponentRepository.deleteAll();
        productRepository.deleteAll();
        rawMaterialRepository.deleteAll();
    }

    @Test
    @Transactional
    void testFindByCode_Success() {
        // Arrange
        Product product = new Product("PROD001", "Produto Teste", new BigDecimal("100.00"));
        productRepository.persist(product);

        // Act
        Product found = productRepository.findByCode("PROD001");

        // Assert
        assertNotNull(found);
        assertEquals("PROD001", found.getCode());
        assertEquals("Produto Teste", found.getName());
        assertEquals(new BigDecimal("100.00"), found.getPrice());
    }

    @Test
    @Transactional
    void testFindByCode_NotFound() {
        // Act
        Product found = productRepository.findByCode("CODIGO_INEXISTENTE");

        // Assert
        assertNull(found);
    }

    @Test
    @Transactional
    void testPersist() {
        // Arrange
        Product product = new Product("PROD002", "Novo Produto", new BigDecimal("250.50"));

        // Act
        productRepository.persist(product);
        Product found = productRepository.findById(product.getId());

        // Assert
        assertNotNull(found);
        assertEquals("PROD002", found.getCode());
        assertEquals("Novo Produto", found.getName());
    }

    @Test
    @Transactional
    void testListAll() {
        // Arrange
        productRepository.persist(new Product("PROD001", "Produto 1", new BigDecimal("100.00")));
        productRepository.persist(new Product("PROD002", "Produto 2", new BigDecimal("200.00")));
        productRepository.persist(new Product("PROD003", "Produto 3", new BigDecimal("300.00")));

        // Act
        var products = productRepository.listAll();

        // Assert
        assertEquals(3, products.size());
    }

    @Test
    @Transactional
    void testDelete() {
        // Arrange
        Product product = new Product("PROD004", "Produto a Deletar", new BigDecimal("150.00"));
        productRepository.persist(product);
        Long id = product.getId();

        // Act
        Product found = productRepository.findById(id);
        productRepository.delete(found);

        // Assert
        assertNull(productRepository.findById(id));
    }

    @Test
    @Transactional
    void testUpdate() {
        // Arrange
        Product product = new Product("PROD005", "Produto Original", new BigDecimal("100.00"));
        productRepository.persist(product);
        Long id = product.getId();

        // Act
        Product found = productRepository.findById(id);
        found.setName("Produto Atualizado");
        found.setPrice(new BigDecimal("150.00"));
        productRepository.persist(found);

        Product updated = productRepository.findById(id);

        // Assert
        assertEquals("Produto Atualizado", updated.getName());
        assertEquals(new BigDecimal("150.00"), updated.getPrice());
    }
}
