package org.acme.resource;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import org.acme.model.Product;
import org.acme.model.ProductComponent;
import org.acme.model.RawMaterial;
import org.acme.repository.ProductComponentRepository;
import org.acme.repository.ProductRepository;
import org.acme.repository.RawMaterialRepository;

@Path("/api/products/{productId}/components")
@Produces("application/json")
@Consumes("application/json")
public class ProductComponentResource {

    @Inject
    ProductComponentRepository productComponentRepository;

    @Inject
    ProductRepository productRepository;

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @GET
    public Response list(@PathParam("productId") Long productId) {
        // Verify product exists
        Product product = productRepository.findById(productId);
        if (product == null) {
            return Response.status(404).entity("{\"error\": \"Product not found\"}").build();
        }

        return Response.ok(productComponentRepository.findByProductId(productId)).build();
    }

    @POST
    @Transactional
    public Response create(@PathParam("productId") Long productId, ProductComponent component) {
        // Verify product exists
        Product product = productRepository.findById(productId);
        if (product == null) {
            return Response.status(404).entity("{\"error\": \"Product not found\"}").build();
        }

        // Validate
        if (component.getRawMaterial() == null || component.getRawMaterial().getId() == null) {
            return Response.status(400).entity("{\"error\": \"Raw material is required\"}").build();
        }

        RawMaterial rawMaterial = rawMaterialRepository.findById(component.getRawMaterial().getId());
        if (rawMaterial == null) {
            return Response.status(404).entity("{\"error\": \"Raw material not found\"}").build();
        }

        if (component.getQuantityRequired() == null || component.getQuantityRequired().signum() <= 0) {
            return Response.status(400).entity("{\"error\": \"Quantity required must be greater than zero\"}").build();
        }

        component.setProduct(product);
        component.setRawMaterial(rawMaterial);
        productComponentRepository.persist(component);
        return Response.status(201).entity(component).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("productId") Long productId, @PathParam("id") Long id, ProductComponent component) {
        // Verify product exists
        Product product = productRepository.findById(productId);
        if (product == null) {
            return Response.status(404).entity("{\"error\": \"Product not found\"}").build();
        }

        ProductComponent existing = productComponentRepository.findByProductIdAndId(productId, id);
        if (existing == null) {
            return Response.status(404).entity("{\"error\": \"Product component not found\"}").build();
        }

        // Validate
        if (component.getQuantityRequired() == null || component.getQuantityRequired().signum() <= 0) {
            return Response.status(400).entity("{\"error\": \"Quantity required must be greater than zero\"}").build();
        }

        existing.setQuantityRequired(component.getQuantityRequired());
        productComponentRepository.persist(existing);
        return Response.ok(existing).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("productId") Long productId, @PathParam("id") Long id) {
        // Verify product exists
        Product product = productRepository.findById(productId);
        if (product == null) {
            return Response.status(404).entity("{\"error\": \"Product not found\"}").build();
        }

        ProductComponent existing = productComponentRepository.findByProductIdAndId(productId, id);
        if (existing == null) {
            return Response.status(404).entity("{\"error\": \"Product component not found\"}").build();
        }

        productComponentRepository.delete(existing);
        return Response.noContent().build();
    }
}
