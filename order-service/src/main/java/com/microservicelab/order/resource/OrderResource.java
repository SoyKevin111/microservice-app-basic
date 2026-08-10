package com.microservicelab.order.resource;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import com.microservicelab.order.dto.OrderRequestDTO;
import com.microservicelab.order.dto.OrderResponseDTO;
import com.microservicelab.order.service.OrderService;

@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {

    private final OrderService orderService;

    public OrderResource(OrderService orderService) {
        this.orderService = orderService;
    }

    @GET
    public List<OrderResponseDTO> listAll() {
        return orderService.listAll();
    }

    @GET
    @Path("/{id}")
    public OrderResponseDTO findById(@PathParam("id") Long id) {
        return orderService.findById(id);
    }

    @POST
    public Response create(@Valid OrderRequestDTO dto, @Context UriInfo uriInfo) {
        OrderResponseDTO created = orderService.createOrder(dto);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.getId())).build();
        return Response.created(location).entity(created).build();
    }
}
