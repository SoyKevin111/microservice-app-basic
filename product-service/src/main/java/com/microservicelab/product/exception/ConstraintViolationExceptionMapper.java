package com.microservicelab.product.exception;

import java.util.List;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<ApiError.FieldError> fieldErrors = exception.getConstraintViolations().stream()
                .map(v -> new ApiError.FieldError(lastNode(v.getPropertyPath().toString()), v.getMessage()))
                .toList();

        ApiError error = new ApiError("Validación fallida", Response.Status.BAD_REQUEST.getStatusCode(),
                "Uno o más campos son inválidos", fieldErrors);
        return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
    }

    private String lastNode(String propertyPath) {
        int idx = propertyPath.lastIndexOf('.');
        return idx == -1 ? propertyPath : propertyPath.substring(idx + 1);
    }
}
