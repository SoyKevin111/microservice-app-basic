package com.microservicelab.order.repository;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

import com.microservicelab.order.model.Order;

@ApplicationScoped
public class OrderRepository implements PanacheRepository<Order> {
}
