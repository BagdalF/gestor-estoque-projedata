package org.acme.service;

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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    ProductRepository productRepository;

    @Mock
    RawMaterialRepository rawMaterialRepository;

    @Mock
    ProductComponentRepository productComponentRepository;

    @InjectMocks
    InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        when(productRepository.listAll()).thenReturn(new ArrayList<>());
        when(rawMaterialRepository.listAll()).thenReturn(new ArrayList<>());
    }

    @Test
    void testGetProductionSuggestions_EmptyDatabase() {
        // Arrange
        when(productRepository.listAll()).thenReturn(new ArrayList<>());
        when(rawMaterialRepository.listAll()).thenReturn(new ArrayList<>());

        // Act
        ProductionSuggestionsResponseDTO result = inventoryService.getProductionSuggestions();

        // Assert
        assertNotNull(result);
        assertTrue(result.getSuggestions().isEmpty());
        assertEquals(BigDecimal.ZERO, result.getTotalRevenue());
    }

    @Test
    void testGetProductionSuggestions_SingleProduct_SufficientStock() {
        // Arrange
        Product product = new Product("PROD001", "Produto Premium", new BigDecimal("1000.00"));
        product.setId(1L);

        RawMaterial material = new RawMaterial("MAT001", "Material Premium", new BigDecimal("100.0000"));
        material.setId(1L);

        ProductComponent component = new ProductComponent(product, material, new BigDecimal("10.0000"));
        component.setId(1L);

        when(productRepository.listAll()).thenReturn(Arrays.asList(product));
        when(rawMaterialRepository.listAll()).thenReturn(Arrays.asList(material));
        when(productComponentRepository.findByProductId(1L)).thenReturn(Arrays.asList(component));

        // Act
        ProductionSuggestionsResponseDTO result = inventoryService.getProductionSuggestions();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getSuggestions().size());
        
        ProductionSuggestionDTO suggestion = result.getSuggestions().get(0);
        assertEquals(1L, suggestion.getProductId());
        assertEquals("Produto Premium", suggestion.getName());
        assertEquals(new BigDecimal("10.0000"), suggestion.getProducibleQuantity()); // 100 / 10 = 10
        assertEquals(new BigDecimal("10000.00"), suggestion.getRevenue()); // 1000 * 10 = 10000
        assertEquals(new BigDecimal("10000.00"), result.getTotalRevenue());
    }

    @Test
    void testGetProductionSuggestions_SingleProduct_InsufficientStock() {
        // Arrange
        Product product = new Product("PROD001", "Produto Teste", new BigDecimal("100.00"));
        product.setId(1L);

        RawMaterial material = new RawMaterial("MAT001", "Material Teste", new BigDecimal("5.0000"));
        material.setId(1L);

        ProductComponent component = new ProductComponent(product, material, new BigDecimal("10.0000"));
        component.setId(1L);

        when(productRepository.listAll()).thenReturn(Arrays.asList(product));
        when(rawMaterialRepository.listAll()).thenReturn(Arrays.asList(material));
        when(productComponentRepository.findByProductId(1L)).thenReturn(Arrays.asList(component));

        // Act
        ProductionSuggestionsResponseDTO result = inventoryService.getProductionSuggestions();

        // Assert
        assertTrue(result.getSuggestions().isEmpty());
        assertEquals(BigDecimal.ZERO, result.getTotalRevenue());
    }

    @Test
    void testGetProductionSuggestions_MultipleProducts_PriorityByPrice() {
        // Arrange
        Product productExpensive = new Product("PROD001", "Produto Caro", new BigDecimal("1000.00"));
        productExpensive.setId(1L);

        Product productCheap = new Product("PROD002", "Produto Barato", new BigDecimal("100.00"));
        productCheap.setId(2L);

        RawMaterial material = new RawMaterial("MAT001", "Material Único", new BigDecimal("100.0000"));
        material.setId(1L);

        ProductComponent comp1 = new ProductComponent(productExpensive, material, new BigDecimal("10.0000"));
        comp1.setId(1L);

        ProductComponent comp2 = new ProductComponent(productCheap, material, new BigDecimal("5.0000"));
        comp2.setId(2L);

        when(productRepository.listAll()).thenReturn(Arrays.asList(productExpensive, productCheap));
        when(rawMaterialRepository.listAll()).thenReturn(Arrays.asList(material));
        when(productComponentRepository.findByProductId(1L)).thenReturn(Arrays.asList(comp1));
        when(productComponentRepository.findByProductId(2L)).thenReturn(Arrays.asList(comp2));

        // Act
        ProductionSuggestionsResponseDTO result = inventoryService.getProductionSuggestions();

        // Assert
        assertEquals(1, result.getSuggestions().size());
        assertEquals("Produto Caro", result.getSuggestions().get(0).getName());
        assertEquals(new BigDecimal("10.0000"), result.getSuggestions().get(0).getProducibleQuantity());
    }

    @Test
    void testGetProductionSuggestions_ProductWithoutComponents() {
        // Arrange
        Product product = new Product("PROD001", "Produto Sem Componentes", new BigDecimal("500.00"));
        product.setId(1L);

        when(productRepository.listAll()).thenReturn(Arrays.asList(product));
        when(rawMaterialRepository.listAll()).thenReturn(new ArrayList<>());
        when(productComponentRepository.findByProductId(1L)).thenReturn(new ArrayList<>());

        // Act
        ProductionSuggestionsResponseDTO result = inventoryService.getProductionSuggestions();

        // Assert
        assertTrue(result.getSuggestions().isEmpty());
        assertEquals(BigDecimal.ZERO, result.getTotalRevenue());
    }

    @Test
    void testGetProductionSuggestions_MultipleComponentsPerProduct() {
        // Arrange
        Product product = new Product("PROD001", "Produto Complexo", new BigDecimal("500.00"));
        product.setId(1L);

        RawMaterial mat1 = new RawMaterial("MAT001", "Material 1", new BigDecimal("100.0000"));
        mat1.setId(1L);

        RawMaterial mat2 = new RawMaterial("MAT002", "Material 2", new BigDecimal("50.0000"));
        mat2.setId(2L);

        ProductComponent comp1 = new ProductComponent(product, mat1, new BigDecimal("10.0000"));
        comp1.setId(1L);

        ProductComponent comp2 = new ProductComponent(product, mat2, new BigDecimal("5.0000"));
        comp2.setId(2L);

        when(productRepository.listAll()).thenReturn(Arrays.asList(product));
        when(rawMaterialRepository.listAll()).thenReturn(Arrays.asList(mat1, mat2));
        when(productComponentRepository.findByProductId(1L)).thenReturn(Arrays.asList(comp1, comp2));

        // Act
        ProductionSuggestionsResponseDTO result = inventoryService.getProductionSuggestions();

        // Assert
        assertEquals(1, result.getSuggestions().size());
        
        ProductionSuggestionDTO suggestion = result.getSuggestions().get(0);
        // Limited by mat2: 50 / 5 = 10
        assertEquals(new BigDecimal("10.0000"), suggestion.getProducibleQuantity());
        assertEquals(new BigDecimal("5000.00"), suggestion.getRevenue());
    }

    @Test
    void testGetProductionSuggestions_AccumulativeRevenue() {
        // Arrange - 2 produtos que podem ser produzidos
        Product prod1 = new Product("PROD001", "Produto 1", new BigDecimal("1000.00"));
        prod1.setId(1L);

        Product prod2 = new Product("PROD002", "Produto 2", new BigDecimal("500.00"));
        prod2.setId(2L);

        RawMaterial mat1 = new RawMaterial("MAT001", "Material 1", new BigDecimal("200.0000"));
        mat1.setId(1L);

        RawMaterial mat2 = new RawMaterial("MAT002", "Material 2", new BigDecimal("100.0000"));
        mat2.setId(2L);

        ProductComponent comp1 = new ProductComponent(prod1, mat1, new BigDecimal("10.0000"));
        comp1.setId(1L);

        ProductComponent comp2 = new ProductComponent(prod2, mat2, new BigDecimal("5.0000"));
        comp2.setId(2L);

        when(productRepository.listAll()).thenReturn(Arrays.asList(prod1, prod2));
        when(rawMaterialRepository.listAll()).thenReturn(Arrays.asList(mat1, mat2));
        when(productComponentRepository.findByProductId(1L)).thenReturn(Arrays.asList(comp1));
        when(productComponentRepository.findByProductId(2L)).thenReturn(Arrays.asList(comp2));

        // Act
        ProductionSuggestionsResponseDTO result = inventoryService.getProductionSuggestions();

        // Assert
        assertEquals(2, result.getSuggestions().size());
        // Total: (1000 * 20) + (500 * 20) = 20000 + 10000 = 30000
        assertEquals(new BigDecimal("30000.00"), result.getTotalRevenue());
    }

    @Test
    void testGetProductionSuggestions_WithDecimalQuantities() {
        // Arrange
        Product product = new Product("PROD001", "Produto com Frações", new BigDecimal("100.50"));
        product.setId(1L);

        RawMaterial material = new RawMaterial("MAT001", "Material Preciso", new BigDecimal("33.5000"));
        material.setId(1L);

        ProductComponent component = new ProductComponent(product, material, new BigDecimal("3.2500"));
        component.setId(1L);

        when(productRepository.listAll()).thenReturn(Arrays.asList(product));
        when(rawMaterialRepository.listAll()).thenReturn(Arrays.asList(material));
        when(productComponentRepository.findByProductId(1L)).thenReturn(Arrays.asList(component));

        // Act
        ProductionSuggestionsResponseDTO result = inventoryService.getProductionSuggestions();

        // Assert
        assertEquals(1, result.getSuggestions().size());
        
        ProductionSuggestionDTO suggestion = result.getSuggestions().get(0);
        // 33.5 / 3.25 = 10.3076... → 10.3076 (rounded down com 4 casas decimais)
        assertEquals(new BigDecimal("10.3076"), suggestion.getProducibleQuantity());
    }
}
