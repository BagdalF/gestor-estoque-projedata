package org.acme.service;

import java.math.BigDecimal;
import java.util.List;

public class ProductionSuggestionsResponseDTO {
    public List<ProductionSuggestionDTO> suggestions;
    public BigDecimal totalRevenue;

    public ProductionSuggestionsResponseDTO(List<ProductionSuggestionDTO> suggestions, BigDecimal totalRevenue) {
        this.suggestions = suggestions;
        this.totalRevenue = totalRevenue;
    }

    public List<ProductionSuggestionDTO> getSuggestions() {
        return suggestions;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
}
