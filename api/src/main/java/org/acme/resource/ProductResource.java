package org.acme.resource;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import org.acme.model.Product;
import org.acme.repository.ProductRepository;

import java.util.List;

@Path("/api/products")
@Produces("application/json")
@Consumes("application/json")
public class ProductResource {

    @Inject
    ProductRepository productRepository;

    @GET
    public List<Product> getAll() {
        return productRepository.listAll();
    }

    @POST
    @Transactional
    public Response create(Product product) {
        // Check for duplicate code
        if (productRepository.findByCode(product.getCode()) != null) {
            return Response.status(409).entity("{\"error\": \"Duplicate code\"}").build();
        }

        // Validate
        if (product.getName() == null || product.getName().isBlank()) {
            return Response.status(400).entity("{\"error\": \"Name is required\"}").build();
        }

        if (product.getPrice() == null || product.getPrice().signum() <= 0) {
            return Response.status(400).entity("{\"error\": \"Price must be greater than zero\"}").build();
        }

        productRepository.persist(product);
        return Response.status(201).entity(product).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, Product product) {
        Product existing = productRepository.findById(id);
        if (existing == null) {
            return Response.status(404).entity("{\"error\": \"Product not found\"}").build();
        }

        // Validate
        if (product.getName() == null || product.getName().isBlank()) {
            return Response.status(400).entity("{\"error\": \"Name is required\"}").build();
        }

        if (product.getPrice() == null || product.getPrice().signum() <= 0) {
            return Response.status(400).entity("{\"error\": \"Price must be greater than zero\"}").build();
        }

        existing.setName(product.getName());
        existing.setPrice(product.getPrice());
        productRepository.persist(existing);
        return Response.ok(existing).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        Product product = productRepository.findById(id);
        if (product == null) {
            return Response.status(404).entity("{\"error\": \"Product not found\"}").build();
        }

        productRepository.delete(product);
        return Response.noContent().build();
    }
}
