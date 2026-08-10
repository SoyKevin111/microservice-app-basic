package com.microservicelab.product.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ProductExceptionMapper implements ExceptionMapper<ProductException> {

    @Override
    public Response toResponse(ProductException exception) {
        // A diferencia de EP-JAVA-SASF-002 (donde este mapper devolvía siempre 500
        // ignorando el status real de la excepción), acá el código HTTP de la
        // respuesta es el mismo que lleva la excepción de negocio.
        ApiError error = new ApiError(exception.getStatus().getReasonPhrase(),
                exception.getStatus().getStatusCode(), exception.getMessage());
        return Response.status(exception.getStatus()).entity(error).build();
    }
}
