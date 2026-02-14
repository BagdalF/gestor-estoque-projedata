package org.acme.repository;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.acme.model.Product;
import org.acme.model.ProductComponent;
import org.acme.model.RawMaterial;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class ProductComponentRepositoryTest {

    @Inject
    ProductComponentRepository productComponentRepository;

    @Inject
    ProductRepository productRepository;

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        // Limpar banco de dados
        productComponentRepository.deleteAll();
        productRepository.deleteAll();
        rawMaterialRepository.deleteAll();
    }

    @Test
    @Transactional
    void testFindByProductId_Success() {
        // Arrange
        Product product = new Product("PROD001", "Produto Teste", new BigDecimal("100.00"));
        RawMaterial material = new RawMaterial("MAT001", "Material 1", new BigDecimal("100.0000"));

        productRepository.persist(product);
        rawMaterialRepository.persist(material);

        ProductComponent component = new ProductComponent(product, material, new BigDecimal("10.5000"));
        productComponentRepository.persist(component);

        // Act
        List<ProductComponent> components = productComponentRepository.findByProductId(product.getId());

        // Assert
        assertEquals(1, components.size());
        assertEquals(product.getId(), components.get(0).getProduct().getId());
        assertEquals(material.getId(), components.get(0).getRawMaterial().getId());
    }

    @Test
    @Transactional
    void testFindByProductId_NoComponents() {
        // Arrange
        Product product = new Product("PROD002", "Produto Sem Componentes", new BigDecimal("200.00"));
        productRepository.persist(product);

        // Act
        List<ProductComponent> components = productComponentRepository.findByProductId(product.getId());

        // Assert
        assertTrue(components.isEmpty());
    }

    @Test
    @Transactional
    void testFindByProductId_MultipleComponents() {
        // Arrange
        Product product = new Product("PROD003", "Produto Complexo", new BigDecimal("300.00"));
        RawMaterial mat1 = new RawMaterial("MAT001", "Material 1", new BigDecimal("100.0000"));
        RawMaterial mat2 = new RawMaterial("MAT002", "Material 2", new BigDecimal("200.0000"));
        RawMaterial mat3 = new RawMaterial("MAT003", "Material 3", new BigDecimal("300.0000"));

        productRepository.persist(product);
        rawMaterialRepository.persist(mat1);
        rawMaterialRepository.persist(mat2);
        rawMaterialRepository.persist(mat3);

        ProductComponent comp1 = new ProductComponent(product, mat1, new BigDecimal("5.0000"));
        ProductComponent comp2 = new ProductComponent(product, mat2, new BigDecimal("10.0000"));
        ProductComponent comp3 = new ProductComponent(product, mat3, new BigDecimal("15.0000"));

        productComponentRepository.persist(comp1);
        productComponentRepository.persist(comp2);
        productComponentRepository.persist(comp3);

        // Act
        List<ProductComponent> components = productComponentRepository.findByProductId(product.getId());

        // Assert
        assertEquals(3, components.size());
    }

    @Test
    @Transactional
    void testFindByProductIdAndId_Success() {
        // Arrange
        Product product = new Product("PROD004", "Produto Teste", new BigDecimal("400.00"));
        RawMaterial material = new RawMaterial("MAT001", "Material 1", new BigDecimal("100.0000"));

        productRepository.persist(product);
        rawMaterialRepository.persist(material);

        ProductComponent component = new ProductComponent(product, material, new BigDecimal("10.0000"));
        productComponentRepository.persist(component);

        // Act
        ProductComponent found = productComponentRepository.findByProductIdAndId(product.getId(), component.getId());

        // Assert
        assertNotNull(found);
        assertEquals(component.getId(), found.getId());
    }

    @Test
    @Transactional
    void testFindByProductIdAndId_NotFound() {
        // Arrange
        Product product = new Product("PROD005", "Produto Teste", new BigDecimal("500.00"));
        productRepository.persist(product);

        // Act
        ProductComponent found = productComponentRepository.findByProductIdAndId(product.getId(), 999L);

        // Assert
        assertNull(found);
    }

    @Test
    @Transactional
    void testPersist() {
        // Arrange
        Product product = new Product("PROD006", "Produto Novo", new BigDecimal("600.00"));
        RawMaterial material = new RawMaterial("MAT001", "Material 1", new BigDecimal("100.0000"));

        productRepository.persist(product);
        rawMaterialRepository.persist(material);

        ProductComponent component = new ProductComponent(product, material, new BigDecimal("20.5000"));

        // Act
        productComponentRepository.persist(component);
        ProductComponent found = productComponentRepository.findById(component.getId());

        // Assert
        assertNotNull(found);
        assertEquals(new BigDecimal("20.5000"), found.getQuantityRequired());
    }

    @Test
    @Transactional
    void testDelete() {
        // Arrange
        Product product = new Product("PROD007", "Produto Teste", new BigDecimal("700.00"));
        RawMaterial material = new RawMaterial("MAT001", "Material 1", new BigDecimal("100.0000"));

        productRepository.persist(product);
        rawMaterialRepository.persist(material);

        ProductComponent component = new ProductComponent(product, material, new BigDecimal("10.0000"));
        productComponentRepository.persist(component);
        Long id = component.getId();

        // Act
        ProductComponent found = productComponentRepository.findById(id);
        productComponentRepository.delete(found);

        // Assert
        assertNull(productComponentRepository.findById(id));
    }
}
