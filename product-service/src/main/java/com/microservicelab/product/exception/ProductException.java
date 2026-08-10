package com.microservicelab.product.exception;

import jakarta.ws.rs.core.Response;

import lombok.Getter;

@Getter
public class ProductException extends RuntimeException {

    private final Response.Status status;

    public ProductException(Response.Status status, String message) {
        super(message);
        this.status = status;
    }

    public static ProductException notFound(Long id) {
        return new ProductException(Response.Status.NOT_FOUND, "Producto " + id + " no existe o está inactivo");
    }

    public static ProductException insufficientStock(Long id, int requested, int available) {
        return new ProductException(Response.Status.CONFLICT,
                "Stock insuficiente para producto " + id + ": solicitado=" + requested + ", disponible=" + available);
    }
}
