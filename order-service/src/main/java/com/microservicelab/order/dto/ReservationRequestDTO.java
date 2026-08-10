package com.microservicelab.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Copia local del contrato de Product Service (POST /products/{id}/reservations).
 * Se duplica a propósito en vez de compartir una librería común entre
 * servicios: el contrato HTTP es el acuerdo entre microservicios, no el
 * código Java. Compartir un JAR de DTOs acoplaría el build de ambos
 * servicios y rompería el despliegue independiente.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationRequestDTO {
    private Long orderId;
    private Integer quantity;
}
