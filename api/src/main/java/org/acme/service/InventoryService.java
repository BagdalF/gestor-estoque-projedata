package org.acme.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.model.Product;
import org.acme.model.ProductComponent;
import org.acme.model.RawMaterial;
import org.acme.repository.ProductComponentRepository;
import org.acme.repository.ProductRepository;
import org.acme.repository.RawMaterialRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@ApplicationScoped
public class InventoryService {

    @Inject
    ProductRepository productRepository;

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @Inject
    ProductComponentRepository productComponentRepository;

    public ProductionSuggestionsResponseDTO getProductionSuggestions() {
        // Load all products
        List<Product> products = productRepository.listAll();

        // Load all raw materials
        List<RawMaterial> rawMaterials = rawMaterialRepository.listAll();

        // Sort products by price DESC (highest price first)
        products.sort((p1, p2) -> p2.getPrice().compareTo(p1.getPrice()));

        // Copy raw material stock to memory
        Map<Long, BigDecimal> memoryStock = new HashMap<>();
        for (RawMaterial material : rawMaterials) {
            memoryStock.put(material.getId(), material.getStockQuantity());
        }

        // Process each product and build suggestions
        List<ProductionSuggestionDTO> suggestions = new ArrayList<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (Product product : products) {
            // Get components for this product
            List<ProductComponent> components = productComponentRepository.findByProductId(product.getId());

            if (components.isEmpty()) {
                continue;
            }

            // Calculate max producible quantity
            BigDecimal maxProducible = calculateMaxProducibleQuantity(components, memoryStock);

            if (maxProducible.compareTo(BigDecimal.ZERO) > 0) {
                // Deduct stock from memory
                for (ProductComponent component : components) {
                    BigDecimal required = component.getQuantityRequired().multiply(maxProducible);
                    memoryStock.put(component.getRawMaterial().getId(),
                            memoryStock.get(component.getRawMaterial().getId()).subtract(required));
                }

                // Calculate revenue
                BigDecimal revenue = product.getPrice().multiply(maxProducible);
                totalRevenue = totalRevenue.add(revenue);

                // Add to suggestions
                suggestions.add(new ProductionSuggestionDTO(
                        product.getId(),
                        product.getName(),
                        product.getPrice(),
                        maxProducible,
                        revenue
                ));
            }
        }

        return new ProductionSuggestionsResponseDTO(suggestions, totalRevenue);
    }

    private BigDecimal calculateMaxProducibleQuantity(List<ProductComponent> components, Map<Long, BigDecimal> memoryStock) {
        BigDecimal maxProducible = null;

        for (ProductComponent component : components) {
            BigDecimal availableStock = memoryStock.get(component.getRawMaterial().getId());
            BigDecimal quantityPerUnit = component.getQuantityRequired();

            if (quantityPerUnit.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }

            BigDecimal producibleFromThisMaterial = availableStock.divide(quantityPerUnit, 4, java.math.RoundingMode.DOWN);

            if (maxProducible == null || producibleFromThisMaterial.compareTo(maxProducible) < 0) {
                maxProducible = producibleFromThisMaterial;
            }
        }

        return maxProducible != null ? maxProducible.setScale(0, RoundingMode.FLOOR) : BigDecimal.ZERO;
    }
}
