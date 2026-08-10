package com.microservicelab.notification.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import com.microservicelab.notification.messaging.OrderCreatedEvent;

/**
 * Notification Service es stateless (sin BD propia): no hay nada que
 * persistir de forma duradera para lo que enseña este proyecto. Este log
 * en memoria simula "la notificación ya fue procesada" y permite
 * inspeccionar/testear qué se consumió sin agregar infraestructura.
 */
@ApplicationScoped
public class NotificationLog {

    private final List<OrderCreatedEvent> received = Collections.synchronizedList(new ArrayList<>());

    public void record(OrderCreatedEvent event) {
        received.add(event);
    }

    public List<OrderCreatedEvent> getReceived() {
        return List.copyOf(received);
    }
}
