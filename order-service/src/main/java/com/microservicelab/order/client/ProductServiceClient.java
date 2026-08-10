package com.microservicelab.order.client;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;

import com.microservicelab.order.dto.ReservationRequestDTO;
import com.microservicelab.order.dto.ReservationResponseDTO;
import com.microservicelab.order.filter.CorrelationIdClientFilter;

/**
 * Cliente REST síncrono hacia Product Service. La URL base se resuelve por
 * configuración (quarkus.rest-client.product-service.url), distinta por
 * perfil: fija en dev/prod, inyectada por WireMock en los tests.
 */
@RegisterRestClient(configKey = "product-service")
@RegisterProvider(CorrelationIdClientFilter.class)
@Path("/products")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ProductServiceClient {

    @POST
    @Path("/{id}/reservations")
    ReservationResponseDTO reserveStock(@PathParam("id") Long productId, ReservationRequestDTO body);
}
