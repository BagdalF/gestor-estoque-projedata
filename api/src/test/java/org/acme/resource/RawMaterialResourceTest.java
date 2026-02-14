package org.acme.resource;

import jakarta.ws.rs.core.Response;
import org.acme.model.RawMaterial;
import org.acme.repository.RawMaterialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RawMaterialResourceTest {

    @Mock
    RawMaterialRepository rawMaterialRepository;

    @InjectMocks
    RawMaterialResource rawMaterialResource;

    private RawMaterial testMaterial;

    @BeforeEach
    void setUp() {
        testMaterial = new RawMaterial("MAT001", "Material Teste", new BigDecimal("100.0000"));
        testMaterial.setId(1L);
    }

    @Test
    void testGetAll() {
        // Arrange
        List<RawMaterial> materials = Arrays.asList(
                new RawMaterial("MAT001", "Material 1", new BigDecimal("100.0000")),
                new RawMaterial("MAT002", "Material 2", new BigDecimal("200.0000"))
        );
        when(rawMaterialRepository.listAll()).thenReturn(materials);

        // Act
        List<RawMaterial> result = rawMaterialResource.getAll();

        // Assert
        assertEquals(2, result.size());
        verify(rawMaterialRepository, times(1)).listAll();
    }

    @Test
    void testGetAll_Empty() {
        // Arrange
        when(rawMaterialRepository.listAll()).thenReturn(new ArrayList<>());

        // Act
        List<RawMaterial> result = rawMaterialResource.getAll();

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void testCreate_Success() {
        // Arrange
        RawMaterial newMaterial = new RawMaterial("MAT_NEW", "Novo Material", new BigDecimal("150.0000"));
        when(rawMaterialRepository.findByCode("MAT_NEW")).thenReturn(null);

        // Act
        Response response = rawMaterialResource.create(newMaterial);

        // Assert
        assertEquals(201, response.getStatus());
    }

    @Test
    void testCreate_DuplicateCode() {
        // Arrange
        RawMaterial existingMaterial = new RawMaterial("MAT001", "Material Existente", new BigDecimal("100.0000"));
        RawMaterial newMaterial = new RawMaterial("MAT001", "Novo Material", new BigDecimal("150.0000"));
        when(rawMaterialRepository.findByCode("MAT001")).thenReturn(existingMaterial);

        // Act
        Response response = rawMaterialResource.create(newMaterial);

        // Assert
        assertEquals(409, response.getStatus());
    }

    @Test
    void testCreate_InvalidName_Null() {
        // Arrange
        RawMaterial newMaterial = new RawMaterial("MAT_NEW", null, new BigDecimal("150.0000"));
        when(rawMaterialRepository.findByCode("MAT_NEW")).thenReturn(null);

        // Act
        Response response = rawMaterialResource.create(newMaterial);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testCreate_InvalidName_Blank() {
        // Arrange
        RawMaterial newMaterial = new RawMaterial("MAT_NEW", "   ", new BigDecimal("150.0000"));
        when(rawMaterialRepository.findByCode("MAT_NEW")).thenReturn(null);

        // Act
        Response response = rawMaterialResource.create(newMaterial);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testCreate_InvalidStockQuantity_Null() {
        // Arrange
        RawMaterial newMaterial = new RawMaterial("MAT_NEW", "Novo Material", null);
        when(rawMaterialRepository.findByCode("MAT_NEW")).thenReturn(null);

        // Act
        Response response = rawMaterialResource.create(newMaterial);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testCreate_InvalidStockQuantity_Negative() {
        // Arrange
        RawMaterial newMaterial = new RawMaterial("MAT_NEW", "Novo Material", new BigDecimal("-100.0000"));
        when(rawMaterialRepository.findByCode("MAT_NEW")).thenReturn(null);

        // Act
        Response response = rawMaterialResource.create(newMaterial);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testCreate_ValidStockQuantity_Zero() {
        // Arrange
        RawMaterial newMaterial = new RawMaterial("MAT_NEW", "Novo Material", BigDecimal.ZERO);
        when(rawMaterialRepository.findByCode("MAT_NEW")).thenReturn(null);

        // Act
        Response response = rawMaterialResource.create(newMaterial);

        // Assert
        assertEquals(201, response.getStatus());
    }

    @Test
    void testUpdate_Success() {
        // Arrange
        RawMaterial existingMaterial = new RawMaterial("MAT001", "Material Antigo", new BigDecimal("100.0000"));
        existingMaterial.setId(1L);

        RawMaterial updateData = new RawMaterial("MAT001", "Material Atualizado", new BigDecimal("150.0000"));

        when(rawMaterialRepository.findById(1L)).thenReturn(existingMaterial);

        // Act
        Response response = rawMaterialResource.update(1L, updateData);

        // Assert
        assertEquals(200, response.getStatus());
    }

    @Test
    void testUpdate_NotFound() {
        // Arrange
        RawMaterial updateData = new RawMaterial("MAT999", "Material Inexistente", new BigDecimal("150.0000"));
        when(rawMaterialRepository.findById(999L)).thenReturn(null);

        // Act
        Response response = rawMaterialResource.update(999L, updateData);

        // Assert
        assertEquals(404, response.getStatus());
    }

    @Test
    void testUpdate_InvalidName_Blank() {
        // Arrange
        RawMaterial existingMaterial = new RawMaterial("MAT001", "Material Antigo", new BigDecimal("100.0000"));
        existingMaterial.setId(1L);

        RawMaterial updateData = new RawMaterial("MAT001", "", new BigDecimal("150.0000"));

        when(rawMaterialRepository.findById(1L)).thenReturn(existingMaterial);

        // Act
        Response response = rawMaterialResource.update(1L, updateData);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testUpdate_InvalidStockQuantity_Negative() {
        // Arrange
        RawMaterial existingMaterial = new RawMaterial("MAT001", "Material Antigo", new BigDecimal("100.0000"));
        existingMaterial.setId(1L);

        RawMaterial updateData = new RawMaterial("MAT001", "Novo Nome", new BigDecimal("-50.0000"));

        when(rawMaterialRepository.findById(1L)).thenReturn(existingMaterial);

        // Act
        Response response = rawMaterialResource.update(1L, updateData);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testDelete_Success() {
        // Arrange
        when(rawMaterialRepository.findById(1L)).thenReturn(testMaterial);

        // Act
        Response response = rawMaterialResource.delete(1L);

        // Assert
        assertEquals(204, response.getStatus());
        verify(rawMaterialRepository, times(1)).delete(testMaterial);
    }

    @Test
    void testDelete_NotFound() {
        // Arrange
        when(rawMaterialRepository.findById(999L)).thenReturn(null);

        // Act
        Response response = rawMaterialResource.delete(999L);

        // Assert
        assertEquals(404, response.getStatus());
        verify(rawMaterialRepository, never()).delete(any());
    }
}
