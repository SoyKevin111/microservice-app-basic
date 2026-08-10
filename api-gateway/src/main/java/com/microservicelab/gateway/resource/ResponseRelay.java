package com.microservicelab.gateway.resource;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Reenvía tal cual el status code y el body de la respuesta del servicio
 * downstream. El Gateway no reinterpreta errores de negocio: si Product
 * Service devuelve 409, el cliente final también ve un 409.
 */
final class ResponseRelay {

    private ResponseRelay() {
    }

    static Response relay(Response downstream) {
        if (downstream.getStatus() == Response.Status.NO_CONTENT.getStatusCode()) {
            return Response.noContent().build();
        }
        Response.ResponseBuilder builder = Response.status(downstream.getStatus());
        if (downstream.hasEntity()) {
            builder.entity(downstream.readEntity(String.class)).type(MediaType.APPLICATION_JSON);
        }
        return builder.build();
    }
}
