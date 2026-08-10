package com.microservicelab.gateway.exception;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Si el servicio downstream está caído (connection refused, DNS, etc.) el
 * REST Client lanza ProcessingException. Sin este mapper, el Gateway
 * respondería 500 genérico; con él, responde 503 explícito indicando cuál
 * fue el problema real (el downstream, no el Gateway en sí).
 */
@Provider
public class DownstreamUnavailableExceptionMapper implements ExceptionMapper<ProcessingException> {

    @Override
    public Response toResponse(ProcessingException exception) {
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .entity("{\"title\":\"Service Unavailable\",\"status\":503,\"error\":\"El servicio downstream no respondió\"}")
                .build();
    }
}
