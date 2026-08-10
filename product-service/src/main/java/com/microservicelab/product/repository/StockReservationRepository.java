package com.microservicelab.product.repository;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

import com.microservicelab.product.model.StockReservation;

@ApplicationScoped
public class StockReservationRepository implements PanacheRepository<StockReservation> {

    public Optional<StockReservation> findByOrderId(Long orderId) {
        return find("orderId", orderId).firstResultOptional();
    }
}
