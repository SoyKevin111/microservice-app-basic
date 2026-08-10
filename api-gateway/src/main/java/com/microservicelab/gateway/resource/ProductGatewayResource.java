package com.microservicelab.gateway.resource;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.microservicelab.gateway.client.ProductServiceClient;

@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
public class ProductGatewayResource {

    private final ProductServiceClient client;

    public ProductGatewayResource(@RestClient ProductServiceClient client) {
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

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response update(@PathParam("id") Long id, String body) {
        return ResponseRelay.relay(client.update(id, body));
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        return ResponseRelay.relay(client.delete(id));
    }
}
