package org.acme.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import org.acme.model.RawMaterial;

@ApplicationScoped
public class RawMaterialRepository implements  PanacheRepositoryBase<RawMaterial, Long> {

    public RawMaterial findByCode(String code) {
        return find("code = ?1", code).firstResult();
    }
}
