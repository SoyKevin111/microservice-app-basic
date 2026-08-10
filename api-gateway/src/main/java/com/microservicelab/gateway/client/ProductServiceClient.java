package com.microservicelab.gateway.client;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import com.microservicelab.gateway.filter.CorrelationIdClientFilter;

/**
 * El Gateway no modela el dominio de Product Service: reenvía el JSON tal
 * cual (String de entrada/salida) y el status code real de la respuesta.
 * Su trabajo es enrutar, no entender el negocio de cada servicio.
 */
@RegisterRestClient(configKey = "product-service")
@RegisterProvider(CorrelationIdClientFilter.class)
@Path("/products")
public interface ProductServiceClient {

    @GET
    Response listAll();

    @GET
    @Path("/{id}")
    Response findById(@PathParam("id") Long id);

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    Response create(String body);

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    Response update(@PathParam("id") Long id, String body);

    @DELETE
    @Path("/{id}")
    Response delete(@PathParam("id") Long id);
}
