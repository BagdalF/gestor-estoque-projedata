package org.acme.resource;

import jakarta.ws.rs.core.Response;
import org.acme.model.Product;
import org.acme.repository.ProductRepository;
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
class ProductResourceTest {

    @Mock
    ProductRepository productRepository;

    @InjectMocks
    ProductResource productResource;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product("PROD001", "Produto Teste", new BigDecimal("100.00"));
        testProduct.setId(1L);
    }

    @Test
    void testGetAll() {
        // Arrange
        List<Product> products = Arrays.asList(
                new Product("PROD001", "Produto 1", new BigDecimal("100.00")),
                new Product("PROD002", "Produto 2", new BigDecimal("200.00"))
        );
        when(productRepository.listAll()).thenReturn(products);

        // Act
        List<Product> result = productResource.getAll();

        // Assert
        assertEquals(2, result.size());
        verify(productRepository, times(1)).listAll();
    }

    @Test
    void testGetAll_Empty() {
        // Arrange
        when(productRepository.listAll()).thenReturn(new ArrayList<>());

        // Act
        List<Product> result = productResource.getAll();

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void testCreate_Success() {
        // Arrange
        Product newProduct = new Product("PROD_NEW", "Novo Produto", new BigDecimal("150.00"));
        when(productRepository.findByCode("PROD_NEW")).thenReturn(null);

        // Act
        Response response = productResource.create(newProduct);

        // Assert
        assertEquals(201, response.getStatus());
    }

    @Test
    void testCreate_DuplicateCode() {
        // Arrange
        Product existingProduct = new Product("PROD001", "Produto Existente", new BigDecimal("100.00"));
        Product newProduct = new Product("PROD001", "Novo Produto", new BigDecimal("150.00"));
        when(productRepository.findByCode("PROD001")).thenReturn(existingProduct);

        // Act
        Response response = productResource.create(newProduct);

        // Assert
        assertEquals(409, response.getStatus());
    }

    @Test
    void testCreate_InvalidName_Null() {
        // Arrange
        Product newProduct = new Product("PROD_NEW", null, new BigDecimal("150.00"));
        when(productRepository.findByCode("PROD_NEW")).thenReturn(null);

        // Act
        Response response = productResource.create(newProduct);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testCreate_InvalidName_Blank() {
        // Arrange
        Product newProduct = new Product("PROD_NEW", "   ", new BigDecimal("150.00"));
        when(productRepository.findByCode("PROD_NEW")).thenReturn(null);

        // Act
        Response response = productResource.create(newProduct);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testCreate_InvalidPrice_Null() {
        // Arrange
        Product newProduct = new Product("PROD_NEW", "Novo Produto", null);
        when(productRepository.findByCode("PROD_NEW")).thenReturn(null);

        // Act
        Response response = productResource.create(newProduct);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testCreate_InvalidPrice_Zero() {
        // Arrange
        Product newProduct = new Product("PROD_NEW", "Novo Produto", BigDecimal.ZERO);
        when(productRepository.findByCode("PROD_NEW")).thenReturn(null);

        // Act
        Response response = productResource.create(newProduct);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testCreate_InvalidPrice_Negative() {
        // Arrange
        Product newProduct = new Product("PROD_NEW", "Novo Produto", new BigDecimal("-100.00"));
        when(productRepository.findByCode("PROD_NEW")).thenReturn(null);

        // Act
        Response response = productResource.create(newProduct);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testUpdate_Success() {
        // Arrange
        Product existingProduct = new Product("PROD001", "Produto Antigo", new BigDecimal("100.00"));
        existingProduct.setId(1L);

        Product updateData = new Product("PROD001", "Produto Atualizado", new BigDecimal("150.00"));

        when(productRepository.findById(1L)).thenReturn(existingProduct);

        // Act
        Response response = productResource.update(1L, updateData);

        // Assert
        assertEquals(200, response.getStatus());
    }

    @Test
    void testUpdate_NotFound() {
        // Arrange
        Product updateData = new Product("PROD999", "Produto Inexistente", new BigDecimal("150.00"));
        when(productRepository.findById(999L)).thenReturn(null);

        // Act
        Response response = productResource.update(999L, updateData);

        // Assert
        assertEquals(404, response.getStatus());
    }

    @Test
    void testUpdate_InvalidName_Null() {
        // Arrange
        Product existingProduct = new Product("PROD001", "Produto Antigo", new BigDecimal("100.00"));
        existingProduct.setId(1L);

        Product updateData = new Product("PROD001", null, new BigDecimal("150.00"));

        when(productRepository.findById(1L)).thenReturn(existingProduct);

        // Act
        Response response = productResource.update(1L, updateData);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testUpdate_InvalidPrice_Zero() {
        // Arrange
        Product existingProduct = new Product("PROD001", "Produto Antigo", new BigDecimal("100.00"));
        existingProduct.setId(1L);

        Product updateData = new Product("PROD001", "Novo Nome", BigDecimal.ZERO);

        when(productRepository.findById(1L)).thenReturn(existingProduct);

        // Act
        Response response = productResource.update(1L, updateData);

        // Assert
        assertEquals(400, response.getStatus());
    }

    @Test
    void testDelete_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(testProduct);

        // Act
        Response response = productResource.delete(1L);

        // Assert
        assertEquals(204, response.getStatus());
        verify(productRepository, times(1)).delete(testProduct);
    }

    @Test
    void testDelete_NotFound() {
        // Arrange
        when(productRepository.findById(999L)).thenReturn(null);

        // Act
        Response response = productResource.delete(999L);

        // Assert
        assertEquals(404, response.getStatus());
        verify(productRepository, never()).delete(any());
    }
}
