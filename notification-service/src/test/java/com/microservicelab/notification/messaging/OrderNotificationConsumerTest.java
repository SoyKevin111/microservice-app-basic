package com.microservicelab.notification.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import com.microservicelab.notification.service.NotificationLog;

/**
 * Unit test puro: el consumo real desde RabbitMQ se verifica manualmente
 * corriendo docker-compose (Order Service publica, este servicio loguea).
 * Acá se prueba la lógica de negocio del consumidor en aislamiento: que el
 * JSON recibido se deserializa y se registra correctamente.
 */
class OrderNotificationConsumerTest {

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    void onOrderCreated_registraElEventoRecibido() throws Exception {
        NotificationLog log = new NotificationLog();
        OrderNotificationConsumer consumer = new OrderNotificationConsumer(log, objectMapper);

        OrderCreatedEvent event = new OrderCreatedEvent(1L, 2L, 3, new BigDecimal("29.97"), Instant.now());
        consumer.onOrderCreated(objectMapper.writeValueAsString(event));

        assertEquals(1, log.getReceived().size());
        assertEquals(event, log.getReceived().get(0));
    }
}
