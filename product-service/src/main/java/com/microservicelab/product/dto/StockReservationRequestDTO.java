package com.microservicelab.product.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Data;

/**
 * orderId identifica al pedido que origina la reserva. Es la clave de
 * idempotencia: la misma orderId nunca descuenta stock dos veces,
 * sin importar cuántas veces Order Service reintente la llamada.
 */
@Data
public class StockReservationRequestDTO {

    @NotNull(message = "orderId es obligatorio")
    private Long orderId;

    @NotNull(message = "quantity es obligatorio")
    @Positive(message = "quantity debe ser mayor a 0")
    private Integer quantity;
}
