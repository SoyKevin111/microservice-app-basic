package com.microservicelab.order.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.jboss.logging.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.quarkus.narayana.jta.QuarkusTransaction;

import com.microservicelab.order.client.ProductServiceGateway;
import com.microservicelab.order.dto.OrderRequestDTO;
import com.microservicelab.order.dto.OrderResponseDTO;
import com.microservicelab.order.dto.ReservationResponseDTO;
import com.microservicelab.order.exception.OrderException;
import com.microservicelab.order.mapper.OrderMapper;
import com.microservicelab.order.messaging.OrderCreatedEvent;
import com.microservicelab.order.model.Order;
import com.microservicelab.order.model.OrderStatus;
import com.microservicelab.order.repository.OrderRepository;

@ApplicationScoped
public class OrderService {

    private static final Logger LOG = Logger.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderMapper mapper;
    private final ProductServiceGateway productServiceGateway;
    private final Emitter<String> orderEventEmitter;
    private final ObjectMapper objectMapper;

    public OrderService(OrderRepository orderRepository, OrderMapper mapper,
            ProductServiceGateway productServiceGateway,
            @Channel("order-events") Emitter<String> orderEventEmitter, ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.mapper = mapper;
        this.productServiceGateway = productServiceGateway;
        this.orderEventEmitter = orderEventEmitter;
        this.objectMapper = objectMapper;
    }

    public List<OrderResponseDTO> listAll() {
        return orderRepository.listAll().stream().map(mapper::toResponseDTO).toList();
    }

    public OrderResponseDTO findById(Long id) {
        Order order = orderRepository.findByIdOptional(id).orElseThrow(() -> OrderException.notFound(id));
        return mapper.toResponseDTO(order);
    }

    /**
     * Flujo completo de creación de un pedido:
     * 1) se persiste el pedido en PENDING en su propia transacción (queda id
     *    asignado, que se usa como clave de idempotencia con Product Service).
     * 2) se llama a Product Service de forma síncrona y resiliente para
     *    reservar stock (fuera de transacción: no queremos mantener una
     *    transacción de BD abierta mientras esperamos una llamada HTTP).
     * 3) según el resultado, una segunda transacción independiente marca el
     *    pedido como CONFIRMED o FAILED. Al ser una transacción aparte, si el
     *    paso 2 falla, el registro PENDING/FAILED igual queda persistido
     *    (auditoría) en vez de hacer rollback de todo el flujo.
     */
    public OrderResponseDTO createOrder(OrderRequestDTO dto) {
        Order order = new Order(null, dto.getProductId(), dto.getQuantity(), null, null, OrderStatus.PENDING,
                Instant.now());
        QuarkusTransaction.requiringNew().run(() -> orderRepository.persist(order));

        try {
            ReservationResponseDTO reservation = productServiceGateway.reserveStock(order.getId(),
                    dto.getProductId(), dto.getQuantity());
            BigDecimal total = reservation.getUnitPrice().multiply(BigDecimal.valueOf(dto.getQuantity()));

            QuarkusTransaction.requiringNew().run(() -> {
                Order managed = orderRepository.findById(order.getId());
                managed.setUnitPrice(reservation.getUnitPrice());
                managed.setTotalPrice(total);
                managed.setStatus(OrderStatus.CONFIRMED);
            });
            order.setUnitPrice(reservation.getUnitPrice());
            order.setTotalPrice(total);
            order.setStatus(OrderStatus.CONFIRMED);

            publishOrderCreatedEvent(order);
            return mapper.toResponseDTO(order);

        } catch (OrderException e) {
            QuarkusTransaction.requiringNew().run(() -> {
                Order managed = orderRepository.findById(order.getId());
                managed.setStatus(OrderStatus.FAILED);
            });
            throw e;
        }
    }

    private void publishOrderCreatedEvent(Order order) {
        OrderCreatedEvent event = new OrderCreatedEvent(order.getId(), order.getProductId(), order.getQuantity(),
                order.getTotalPrice(), Instant.now());
        LOG.infof("Publicando order-created para pedido %d", order.getId());
        try {
            // Se serializa a mano en vez de dejar que el conector convierta el POJO:
            // así el contrato del mensaje (el JSON) queda explícito acá mismo, sin
            // depender de configuración implícita de content-type para saber cómo
            // viaja el payload por RabbitMQ.
            orderEventEmitter.send(objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo serializar OrderCreatedEvent", e);
        }
    }
}
