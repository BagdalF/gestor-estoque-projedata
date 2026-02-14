package org.acme.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import org.acme.service.InventoryService;
import org.acme.service.ProductionSuggestionsResponseDTO;

@Path("/api/production")
@Produces("application/json")
public class ProductionResource {

    @Inject
    InventoryService inventoryService;

    @GET
    @Path("/suggestions")
    public ProductionSuggestionsResponseDTO getSuggestions() {
        return inventoryService.getProductionSuggestions();
    }
}
