package com.microservicelab.order.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.microservicelab.order.dto.ReservationRequestDTO;
import com.microservicelab.order.dto.ReservationResponseDTO;
import com.microservicelab.order.exception.OrderException;

/**
 * Unit test puro: verifica solo la lógica de traducción de errores HTTP del
 * cliente a OrderException. Los interceptores @Retry/@CircuitBreaker/@Fallback
 * no se ejercitan acá (necesitan el contenedor CDI de Quarkus) — eso se
 * cubre en OrderResourceIntegrationTest con WireMock.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceGatewayTest {

    @Mock
    private ProductServiceClient client;

    @Test
    void reserveStock_devuelveReserva_cuandoClienteResponde() {
        when(client.reserveStock(eq(1L), any())).thenReturn(new ReservationResponseDTO(10L, 1L, 2, BigDecimal.TEN));

        ProductServiceGateway gateway = new ProductServiceGateway(client);
        ReservationResponseDTO result = gateway.reserveStock(10L, 1L, 2);

        assertEquals(BigDecimal.TEN, result.getUnitPrice());
    }

    @Test
    void reserveStock_traduce409_aConflict() {
        when(client.reserveStock(eq(1L), any(ReservationRequestDTO.class)))
                .thenThrow(new WebApplicationException(Response.status(409).build()));

        ProductServiceGateway gateway = new ProductServiceGateway(client);
        OrderException ex = assertThrows(OrderException.class, () -> gateway.reserveStock(10L, 1L, 2));
        assertEquals(409, ex.getStatus().getStatusCode());
    }

    @Test
    void reserveStock_traduce404_aNotFound() {
        when(client.reserveStock(eq(1L), any(ReservationRequestDTO.class)))
                .thenThrow(new WebApplicationException(Response.status(404).build()));

        ProductServiceGateway gateway = new ProductServiceGateway(client);
        OrderException ex = assertThrows(OrderException.class, () -> gateway.reserveStock(10L, 1L, 2));
        assertEquals(404, ex.getStatus().getStatusCode());
    }
}
