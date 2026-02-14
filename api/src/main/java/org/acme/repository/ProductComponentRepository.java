package org.acme.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.model.ProductComponent;

import java.util.List;

@ApplicationScoped
public class ProductComponentRepository implements PanacheRepositoryBase<ProductComponent, Long> {

    public List<ProductComponent> findByProductId(Long productId) {
        return find("product.id = ?1", productId).list();
    }

    public ProductComponent findByProductIdAndId(Long productId, Long id) {
        return find("id = ?1 and product.id = ?2", id, productId).firstResult();
    }
}
