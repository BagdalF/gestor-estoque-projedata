package org.acme.service;

import java.math.BigDecimal;

public class ProductionSuggestionDTO {
    public Long productId;
    public String name;
    public BigDecimal price;
    public BigDecimal producibleQuantity;
    public BigDecimal revenue;

    public ProductionSuggestionDTO(Long productId, String name, BigDecimal price, BigDecimal producibleQuantity, BigDecimal revenue) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.producibleQuantity = producibleQuantity;
        this.revenue = revenue;
    }

    public Long getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getProducibleQuantity() {
        return producibleQuantity;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }
}
