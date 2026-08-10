package com.microservicelab.product.repository;

import java.util.List;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

import com.microservicelab.product.model.Product;

@ApplicationScoped
public class ProductRepository implements PanacheRepository<Product> {

    public List<Product> listActive() {
        return list("active", true);
    }

    public Optional<Product> findActiveById(Long id) {
        return find("id = ?1 and active = true", id).firstResultOptional();
    }
}
