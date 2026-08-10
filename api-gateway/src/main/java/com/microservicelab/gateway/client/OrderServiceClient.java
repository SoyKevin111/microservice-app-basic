package com.microservicelab.gateway.client;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import com.microservicelab.gateway.filter.CorrelationIdClientFilter;

@RegisterRestClient(configKey = "order-service")
@RegisterProvider(CorrelationIdClientFilter.class)
@Path("/orders")
public interface OrderServiceClient {

    @GET
    Response listAll();

    @GET
    @Path("/{id}")
    Response findById(@PathParam("id") Long id);

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    Response create(String body);
}
