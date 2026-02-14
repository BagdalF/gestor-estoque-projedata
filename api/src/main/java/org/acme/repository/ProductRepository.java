package org.acme.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.model.Product;

@ApplicationScoped
public class ProductRepository implements  PanacheRepositoryBase<Product, Long> {

    public Product findByCode(String code) {
        return find("code = ?1", code).firstResult();
    }
}
