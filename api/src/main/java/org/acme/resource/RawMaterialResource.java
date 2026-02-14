package org.acme.resource;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import org.acme.model.RawMaterial;
import org.acme.repository.RawMaterialRepository;

import java.util.List;

@Path("/api/raw-materials")
@Produces("application/json")
@Consumes("application/json")
public class RawMaterialResource {

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @GET
    public List<RawMaterial> getAll() {
        return rawMaterialRepository.listAll();
    }

    @POST
    @Transactional
    public Response create(RawMaterial rawMaterial) {
        // Check for duplicate code
        if (rawMaterialRepository.findByCode(rawMaterial.getCode()) != null) {
            return Response.status(409).entity("{\"error\": \"Duplicate code\"}").build();
        }

        // Validate
        if (rawMaterial.getName() == null || rawMaterial.getName().isBlank()) {
            return Response.status(400).entity("{\"error\": \"Name is required\"}").build();
        }

        if (rawMaterial.getStockQuantity() == null || rawMaterial.getStockQuantity().signum() < 0) {
            return Response.status(400).entity("{\"error\": \"Stock quantity cannot be negative\"}").build();
        }

        rawMaterialRepository.persist(rawMaterial);
        return Response.status(201).entity(rawMaterial).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, RawMaterial rawMaterial) {
        RawMaterial existing = rawMaterialRepository.findById(id);
        if (existing == null) {
            return Response.status(404).entity("{\"error\": \"Raw material not found\"}").build();
        }

        // Validate
        if (rawMaterial.getName() == null || rawMaterial.getName().isBlank()) {
            return Response.status(400).entity("{\"error\": \"Name is required\"}").build();
        }

        if (rawMaterial.getStockQuantity() == null || rawMaterial.getStockQuantity().signum() < 0) {
            return Response.status(400).entity("{\"error\": \"Stock quantity cannot be negative\"}").build();
        }

        existing.setName(rawMaterial.getName());
        existing.setStockQuantity(rawMaterial.getStockQuantity());
        rawMaterialRepository.persist(existing);
        return Response.ok(existing).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        RawMaterial rawMaterial = rawMaterialRepository.findById(id);
        if (rawMaterial == null) {
            return Response.status(404).entity("{\"error\": \"Raw material not found\"}").build();
        }

        rawMaterialRepository.delete(rawMaterial);
        return Response.noContent().build();
    }
}
