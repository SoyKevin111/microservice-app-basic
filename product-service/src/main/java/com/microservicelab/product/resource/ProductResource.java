package com.microservicelab.product.resource;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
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
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Context;

import com.microservicelab.product.dto.ProductRequestDTO;
import com.microservicelab.product.dto.ProductResponseDTO;
import com.microservicelab.product.dto.StockReservationRequestDTO;
import com.microservicelab.product.dto.StockReservationResponseDTO;
import com.microservicelab.product.service.ProductService;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

    private final ProductService productService;

    public ProductResource(ProductService productService) {
        this.productService = productService;
    }

    @GET
    public List<ProductResponseDTO> listAll() {
        return productService.listAll();
    }

    @GET
    @Path("/{id}")
    public ProductResponseDTO findById(@PathParam("id") Long id) {
        return productService.findById(id);
    }

    @POST
    public Response create(@Valid ProductRequestDTO dto, @Context UriInfo uriInfo) {
        ProductResponseDTO created = productService.create(dto);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.getId())).build();
        return Response.created(location).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public ProductResponseDTO update(@PathParam("id") Long id, @Valid ProductRequestDTO dto) {
        return productService.update(id, dto);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        productService.delete(id);
        return Response.noContent().build();
    }

    /**
     * Endpoint consumido de forma síncrona por Order Service para reservar
     * stock al confirmar un pedido. Ver ProductService#reserveStock para el
     * detalle de por qué es idempotente.
     */
    @POST
    @Path("/{id}/reservations")
    public Response reserveStock(@PathParam("id") Long id, @Valid StockReservationRequestDTO dto) {
        StockReservationResponseDTO reservation = productService.reserveStock(id, dto);
        return Response.status(Response.Status.CREATED).entity(reservation).build();
    }
}
