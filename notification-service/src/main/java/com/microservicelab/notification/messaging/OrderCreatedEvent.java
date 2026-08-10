package com.microservicelab.notification.messaging;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Copia local del evento publicado por Order Service. Mismo criterio que
 * ReservationRequestDTO en order-service: el contrato es el JSON del
 * mensaje, no una clase Java compartida entre servicios.
 */
public record OrderCreatedEvent(Long orderId, Long productId, Integer quantity, BigDecimal totalPrice,
        Instant createdAt) {
}
