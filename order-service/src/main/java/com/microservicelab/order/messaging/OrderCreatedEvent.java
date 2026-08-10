package com.microservicelab.order.messaging;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Payload del evento publicado en RabbitMQ cuando un pedido queda CONFIRMED.
 * Notification Service tiene su propia copia de esta clase: el contrato es
 * el JSON, no un JAR compartido (ver ReservationRequestDTO para la misma
 * decisión del lado síncrono).
 */
public record OrderCreatedEvent(Long orderId, Long productId, Integer quantity, BigDecimal totalPrice,
        Instant createdAt) {
}
