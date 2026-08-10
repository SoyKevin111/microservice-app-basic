package com.microservicelab.order.filter;

import java.io.IOException;

import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;

import org.jboss.logging.MDC;

/**
 * Propaga el correlationId activo (seteado por CorrelationIdFilter en la
 * request entrante) hacia cualquier llamada saliente hecha con el REST
 * Client. Así el mismo id aparece en los logs de Product Service para la
 * misma operación end-to-end.
 */
public class CorrelationIdClientFilter implements ClientRequestFilter {

    @Override
    public void filter(ClientRequestContext requestContext) throws IOException {
        Object correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
        if (correlationId != null) {
            requestContext.getHeaders().putSingle(CorrelationIdFilter.HEADER, correlationId.toString());
        }
    }
}
