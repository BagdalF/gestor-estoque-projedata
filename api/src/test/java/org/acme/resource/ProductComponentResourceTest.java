package org.acme.resource;

import jakarta.ws.rs.core.Response;
import org.acme.model.Product;
import org.acme.model.ProductComponent;
import org.acme.model.RawMaterial;
import org.acme.repository.ProductComponentRepository;
import org.acme.repository.ProductRepository;
import org.acme.repository.RawMaterialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductComponentResourceTest {

    @Mock
    ProductComponentRepository productComponentRepository;

    @Mock
    ProductRepository productRepository;

    @Mock
    RawMaterialRepository rawMaterialRepository;

    @InjectMocks
    ProductComponentResource productComponentResource;

    private Product testProduct;
    private RawMaterial testMaterial;
    private ProductComponent testComponent;

    @BeforeEach
    void setUp() {
        testProduct = new Product("PROD001", "Produto Teste", new BigDecimal("100.00"));
        testProduct.setId(1L);

        testMaterial = new RawMaterial("MAT001", "Material Teste", new BigDecimal("100.0000"));
        testMaterial.setId(1L);

        testComponent = new ProductComponent(testProduct, testMaterial, new BigDecimal("10.0000"));
        testComponent.setId(1L);
    }

    @Test
    void testCreate_Success() {
        // Arrange
        ProductComponent newComponent = new ProductComponent();
        newComponent.setProduct(new Product());
        newComponent.getProduct().setId(1L);
        newComponent.setRawMaterial(new RawMaterial());
        newComponent.getRawMaterial().setId(1L);
        newComponent.setQuantityRequired(new BigDecimal("5.0000"));

        when(productRepository.findById(1L)).thenReturn(testProduct);
        when(rawMaterialRepository.findById(1L)).thenReturn(testMaterial);

        // Act
        Response response = productComponentResource.create(1L, newComponent);

        // Assert
        assertEquals(201, response.getStatus());
    }

    @Test
    void testCreate_ProductNotFound() {
        // Arrange
        ProductComponent newComponent = new ProductComponent();
        newComponent.setProduct(new Product());
        newComponent.getProduct().setId(1L);
        newComponent.setRawMaterial(new RawMaterial());
        newComponent.getRawMaterial().setId(1L);
        newComponent.setQuantityRequired(new BigDecimal("5.0000"));

        when(productRepository.findById(1L)).thenReturn(null);

        // Act
        Response response = productComponentResource.create(1L, newComponent);

        // Assert
        assertEquals(404, response.getStatus());
    }

    @Test
    void testCreate_RawMaterialNotFound() {
        // Arrange
        ProductComponent newComponent = new ProductComponent();
        newComponent.setProduct(new Product());
        newComponent.getProduct().setId(1L);
        newComponent.setRawMaterial(new RawMaterial());
        newComponent.getRawMaterial().setId(999L);
        newComponent.setQuantityRequired(new BigDecimal("5.0000"));

        when(productRepository.findById(1L)).thenReturn(testProduct);
        when(rawMaterialRepository.findById(999L)).thenReturn(null);

        // Act
        Response response = productComponentResource.create(1L, newComponent);

        // Assert
        assertEquals(404, response.getStatus());
    }

    @Test
    void testCreate_RawMaterialNull() {
        // Arrange
        ProductComponent newComponent = new ProductComponent();
        newComponent.setProduct(new Product());
        newComponent.getProduct().setId(1L);
        newComponent.setRawMaterial(null);
        newComponent.setQuantityRequired(new BigDecimal("5.0000"));

        when(productRepository.findById(1L)).thenReturn(testProduct);

        // Act
        Response response = productComponentResource.create(1L, newComponent);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testCreate_RawMaterialIdNull() {
        // Arrange
        ProductComponent newComponent = new ProductComponent();
        newComponent.setProduct(new Product());
        newComponent.getProduct().setId(1L);
        newComponent.setRawMaterial(new RawMaterial());
        newComponent.getRawMaterial().setId(null);
        newComponent.setQuantityRequired(new BigDecimal("5.0000"));

        when(productRepository.findById(1L)).thenReturn(testProduct);

        // Act
        Response response = productComponentResource.create(1L, newComponent);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testCreate_InvalidQuantity_Null() {
        // Arrange
        ProductComponent newComponent = new ProductComponent();
        newComponent.setProduct(new Product());
        newComponent.getProduct().setId(1L);
        newComponent.setRawMaterial(new RawMaterial());
        newComponent.getRawMaterial().setId(1L);
        newComponent.setQuantityRequired(null);

        when(productRepository.findById(1L)).thenReturn(testProduct);
        when(rawMaterialRepository.findById(1L)).thenReturn(testMaterial);

        // Act
        Response response = productComponentResource.create(1L, newComponent);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testCreate_InvalidQuantity_Zero() {
        // Arrange
        ProductComponent newComponent = new ProductComponent();
        newComponent.setProduct(new Product());
        newComponent.getProduct().setId(1L);
        newComponent.setRawMaterial(new RawMaterial());
        newComponent.getRawMaterial().setId(1L);
        newComponent.setQuantityRequired(BigDecimal.ZERO);

        when(productRepository.findById(1L)).thenReturn(testProduct);
        when(rawMaterialRepository.findById(1L)).thenReturn(testMaterial);

        // Act
        Response response = productComponentResource.create(1L, newComponent);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testCreate_InvalidQuantity_Negative() {
        // Arrange
        ProductComponent newComponent = new ProductComponent();
        newComponent.setProduct(new Product());
        newComponent.getProduct().setId(1L);
        newComponent.setRawMaterial(new RawMaterial());
        newComponent.getRawMaterial().setId(1L);
        newComponent.setQuantityRequired(new BigDecimal("-5.0000"));

        when(productRepository.findById(1L)).thenReturn(testProduct);
        when(rawMaterialRepository.findById(1L)).thenReturn(testMaterial);

        // Act
        Response response = productComponentResource.create(1L, newComponent);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testUpdate_Success() {
        // Arrange
        ProductComponent updateData = new ProductComponent();
        updateData.setQuantityRequired(new BigDecimal("15.0000"));

        when(productRepository.findById(1L)).thenReturn(testProduct);
        when(productComponentRepository.findByProductIdAndId(1L, 1L)).thenReturn(testComponent);

        // Act
        Response response = productComponentResource.update(1L, 1L, updateData);

        // Assert
        assertEquals(200, response.getStatus());
    }

    @Test
    void testUpdate_ProductNotFound() {
        // Arrange
        ProductComponent updateData = new ProductComponent();
        updateData.setQuantityRequired(new BigDecimal("15.0000"));

        when(productRepository.findById(1L)).thenReturn(null);

        // Act
        Response response = productComponentResource.update(1L, 1L, updateData);

        // Assert
        assertEquals(404, response.getStatus());
    }

    @Test
    void testUpdate_ComponentNotFound() {
        // Arrange
        ProductComponent updateData = new ProductComponent();
        updateData.setQuantityRequired(new BigDecimal("15.0000"));

        when(productRepository.findById(1L)).thenReturn(testProduct);
        when(productComponentRepository.findByProductIdAndId(1L, 999L)).thenReturn(null);

        // Act
        Response response = productComponentResource.update(1L, 999L, updateData);

        // Assert
        assertEquals(404, response.getStatus());
    }

    @Test
    void testUpdate_InvalidQuantity_Zero() {
        // Arrange
        ProductComponent updateData = new ProductComponent();
        updateData.setQuantityRequired(BigDecimal.ZERO);

        when(productRepository.findById(1L)).thenReturn(testProduct);
        when(productComponentRepository.findByProductIdAndId(1L, 1L)).thenReturn(testComponent);

        // Act
        Response response = productComponentResource.update(1L, 1L, updateData);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testUpdate_InvalidQuantity_Negative() {
        // Arrange
        ProductComponent updateData = new ProductComponent();
        updateData.setQuantityRequired(new BigDecimal("-5.0000"));

        when(productRepository.findById(1L)).thenReturn(testProduct);
        when(productComponentRepository.findByProductIdAndId(1L, 1L)).thenReturn(testComponent);

        // Act
        Response response = productComponentResource.update(1L, 1L, updateData);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testDelete_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(testProduct);
        when(productComponentRepository.findByProductIdAndId(1L, 1L)).thenReturn(testComponent);

        // Act
        Response response = productComponentResource.delete(1L, 1L);

        // Assert
        assertEquals(204, response.getStatus());
        verify(productComponentRepository, times(1)).delete(testComponent);
    }

    @Test
    void testDelete_ProductNotFound() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(null);

        // Act
        Response response = productComponentResource.delete(1L, 1L);

        // Assert
        assertEquals(404, response.getStatus());
        verify(productComponentRepository, never()).delete(any());
    }

    @Test
    void testDelete_ComponentNotFound() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(testProduct);
        when(productComponentRepository.findByProductIdAndId(1L, 999L)).thenReturn(null);

        // Act
        Response response = productComponentResource.delete(1L, 999L);

        // Assert
        assertEquals(404, response.getStatus());
        verify(productComponentRepository, never()).delete(any());
    }
}
