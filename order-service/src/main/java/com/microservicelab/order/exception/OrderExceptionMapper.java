package com.microservicelab.order.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class OrderExceptionMapper implements ExceptionMapper<OrderException> {

    @Override
    public Response toResponse(OrderException exception) {
        ApiError error = new ApiError(exception.getStatus().getReasonPhrase(),
                exception.getStatus().getStatusCode(), exception.getMessage());
        return Response.status(exception.getStatus()).entity(error).build();
    }
}
