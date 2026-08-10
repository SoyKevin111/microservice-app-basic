package com.microservicelab.gateway.resource;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.microservicelab.gateway.client.OrderServiceClient;

@Path("/api/orders")
@Produces(MediaType.APPLICATION_JSON)
public class OrderGatewayResource {

    private final OrderServiceClient client;

    public OrderGatewayResource(@RestClient OrderServiceClient client) {
        this.client = client;
    }

    @GET
    public Response listAll() {
        return ResponseRelay.relay(client.listAll());
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        return ResponseRelay.relay(client.findById(id));
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response create(String body) {
        return ResponseRelay.relay(client.create(body));
    }
}
