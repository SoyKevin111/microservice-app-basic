package com.microservicelab.order.exception;

import jakarta.ws.rs.core.Response;

import lombok.Getter;

@Getter
public class OrderException extends RuntimeException {

    private final Response.Status status;

    public OrderException(Response.Status status, String message) {
        super(message);
        this.status = status;
    }

    public static OrderException notFound(Long id) {
        return new OrderException(Response.Status.NOT_FOUND, "Pedido " + id + " no existe");
    }

    public static OrderException productServiceUnavailable(Long orderId) {
        return new OrderException(Response.Status.SERVICE_UNAVAILABLE,
                "No se pudo confirmar el pedido " + orderId + ": Product Service no respondió tras los reintentos");
    }
}
