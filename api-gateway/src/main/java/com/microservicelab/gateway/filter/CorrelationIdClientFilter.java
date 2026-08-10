package com.microservicelab.gateway.filter;

import java.io.IOException;

import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;

import org.jboss.logging.MDC;

public class CorrelationIdClientFilter implements ClientRequestFilter {

    @Override
    public void filter(ClientRequestContext requestContext) throws IOException {
        Object correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
        if (correlationId != null) {
            requestContext.getHeaders().putSingle(CorrelationIdFilter.HEADER, correlationId.toString());
        }
    }
}
