package org.acme.repository;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.acme.model.RawMaterial;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class RawMaterialRepositoryTest {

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
        RawMaterial material = new RawMaterial("MAT001", "Matéria Prima 1", new BigDecimal("100.5000"));
        rawMaterialRepository.persist(material);

        // Act
        RawMaterial found = rawMaterialRepository.findByCode("MAT001");

        // Assert
        assertNotNull(found);
        assertEquals("MAT001", found.getCode());
        assertEquals("Matéria Prima 1", found.getName());
        assertEquals(new BigDecimal("100.5000"), found.getStockQuantity());
    }

    @Test
    @Transactional
    void testFindByCode_NotFound() {
        // Act
        RawMaterial found = rawMaterialRepository.findByCode("MAT_INEXISTENTE");

        // Assert
        assertNull(found);
    }

    @Test
    @Transactional
    void testPersist() {
        // Arrange
        RawMaterial material = new RawMaterial("MAT002", "Matéria Prima 2", new BigDecimal("250.7500"));

        // Act
        rawMaterialRepository.persist(material);
        RawMaterial found = rawMaterialRepository.findById(material.getId());

        // Assert
        assertNotNull(found);
        assertEquals("MAT002", found.getCode());
        assertEquals("Matéria Prima 2", found.getName());
    }

    @Test
    @Transactional
    void testListAll() {
        // Arrange
        rawMaterialRepository.persist(new RawMaterial("MAT001", "Material 1", new BigDecimal("100.0000")));
        rawMaterialRepository.persist(new RawMaterial("MAT002", "Material 2", new BigDecimal("200.0000")));
        rawMaterialRepository.persist(new RawMaterial("MAT003", "Material 3", new BigDecimal("300.0000")));

        // Act
        var materials = rawMaterialRepository.listAll();

        // Assert
        assertEquals(3, materials.size());
    }

    @Test
    @Transactional
    void testDelete() {
        // Arrange
        RawMaterial material = new RawMaterial("MAT004", "Material a Deletar", new BigDecimal("150.0000"));
        rawMaterialRepository.persist(material);
        Long id = material.getId();

        // Act
        RawMaterial found = rawMaterialRepository.findById(id);
        rawMaterialRepository.delete(found);

        // Assert
        assertNull(rawMaterialRepository.findById(id));
    }

    @Test
    @Transactional
    void testUpdate() {
        // Arrange
        RawMaterial material = new RawMaterial("MAT005", "Material Original", new BigDecimal("100.0000"));
        rawMaterialRepository.persist(material);
        Long id = material.getId();

        // Act
        RawMaterial found = rawMaterialRepository.findById(id);
        found.setName("Material Atualizado");
        found.setStockQuantity(new BigDecimal("250.5000"));
        rawMaterialRepository.persist(found);

        RawMaterial updated = rawMaterialRepository.findById(id);

        // Assert
        assertEquals("Material Atualizado", updated.getName());
        assertEquals(new BigDecimal("250.5000"), updated.getStockQuantity());
    }
}
