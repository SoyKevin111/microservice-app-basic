package com.microservicelab.order.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.microservicelab.order.dto.ReservationRequestDTO;
import com.microservicelab.order.dto.ReservationResponseDTO;
import com.microservicelab.order.exception.OrderException;

/**
 * Aísla en un bean propio la llamada resiliente a Product Service. Tiene que
 * ser un bean distinto de OrderService: las anotaciones de fault tolerance
 * son interceptores CDI, y un método no se auto-intercepta si se llama
 * "this.metodo()" dentro del mismo bean (self-invocation). Por eso este
 * gateway existe como clase separada, no como un método más de OrderService.
 */
@ApplicationScoped
public class ProductServiceGateway {

    private final ProductServiceClient client;

    public ProductServiceGateway(@RestClient ProductServiceClient client) {
        this.client = client;
    }

    @Timeout(2000)
    @Retry(maxRetries = 3, delay = 200, abortOn = OrderException.class)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 5000)
    @Fallback(fallbackMethod = "reserveStockFallback", skipOn = OrderException.class)
    public ReservationResponseDTO reserveStock(Long orderId, Long productId, int quantity) {
        try {
            return client.reserveStock(productId, new ReservationRequestDTO(orderId, quantity));
        } catch (WebApplicationException e) {
            int status = e.getResponse().getStatus();
            // 409/404 son rechazos de negocio de Product Service, no fallas
            // transitorias: no tiene sentido reintentarlos ni abrir el circuito.
            if (status == Response.Status.CONFLICT.getStatusCode()) {
                throw new OrderException(Response.Status.CONFLICT,
                        "Stock insuficiente en Product Service para el producto " + productId);
            }
            if (status == Response.Status.NOT_FOUND.getStatusCode()) {
                throw new OrderException(Response.Status.NOT_FOUND,
                        "Producto " + productId + " no existe en Product Service");
            }
            // Cualquier otro código (5xx, etc.) sí se trata como falla transitoria.
            throw e;
        }
    }

    private ReservationResponseDTO reserveStockFallback(Long orderId, Long productId, int quantity) {
        throw OrderException.productServiceUnavailable(orderId);
    }
}
