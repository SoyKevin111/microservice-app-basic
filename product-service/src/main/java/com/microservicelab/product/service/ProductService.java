package com.microservicelab.product.service;

import java.time.Instant;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import com.microservicelab.product.dto.ProductRequestDTO;
import com.microservicelab.product.dto.ProductResponseDTO;
import com.microservicelab.product.dto.StockReservationRequestDTO;
import com.microservicelab.product.dto.StockReservationResponseDTO;
import com.microservicelab.product.exception.ProductException;
import com.microservicelab.product.mapper.ProductMapper;
import com.microservicelab.product.model.Product;
import com.microservicelab.product.model.StockReservation;
import com.microservicelab.product.repository.ProductRepository;
import com.microservicelab.product.repository.StockReservationRepository;

@ApplicationScoped
public class ProductService {

    private final ProductRepository productRepository;
    private final StockReservationRepository reservationRepository;
    private final ProductMapper mapper;

    public ProductService(ProductRepository productRepository, StockReservationRepository reservationRepository,
            ProductMapper mapper) {
        this.productRepository = productRepository;
        this.reservationRepository = reservationRepository;
        this.mapper = mapper;
    }

    public List<ProductResponseDTO> listAll() {
        return productRepository.listActive().stream().map(mapper::toResponseDTO).toList();
    }

    public ProductResponseDTO findById(Long id) {
        Product product = productRepository.findActiveById(id).orElseThrow(() -> ProductException.notFound(id));
        return mapper.toResponseDTO(product);
    }

    @Transactional
    public ProductResponseDTO create(ProductRequestDTO dto) {
        Product product = mapper.toEntity(dto);
        product.setActive(true);
        productRepository.persist(product);
        return mapper.toResponseDTO(product);
    }

    @Transactional
    public ProductResponseDTO update(Long id, ProductRequestDTO dto) {
        Product product = productRepository.findActiveById(id).orElseThrow(() -> ProductException.notFound(id));
        mapper.updateEntityFromDto(dto, product);
        // dirty checking: al estar la entidad managed dentro de la transacción,
        // Hibernate hace flush del UPDATE al confirmar, sin persist()/merge() explícito.
        return mapper.toResponseDTO(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findActiveById(id).orElseThrow(() -> ProductException.notFound(id));
        product.setActive(false);
    }

    /**
     * Reserva stock para un pedido. Es idempotente: si orderId ya tiene una
     * reserva aplicada, devuelve el mismo resultado sin volver a descontar stock.
     * Esto es lo que permite que Order Service reintente esta llamada de forma
     * segura ante un timeout sin arriesgarse a descontar stock dos veces.
     */
    @Transactional
    public StockReservationResponseDTO reserveStock(Long productId, StockReservationRequestDTO dto) {
        var existing = reservationRepository.findByOrderId(dto.getOrderId());
        if (existing.isPresent()) {
            StockReservation reservation = existing.get();
            Product product = productRepository.findByIdOptional(reservation.getProductId())
                    .orElseThrow(() -> ProductException.notFound(productId));
            return new StockReservationResponseDTO(reservation.getOrderId(), reservation.getProductId(),
                    reservation.getQuantity(), product.getPrice());
        }

        Product product = productRepository.findActiveById(productId).orElseThrow(() -> ProductException.notFound(productId));
        if (product.getStock() < dto.getQuantity()) {
            throw ProductException.insufficientStock(productId, dto.getQuantity(), product.getStock());
        }

        product.setStock(product.getStock() - dto.getQuantity());
        reservationRepository
                .persist(new StockReservation(null, dto.getOrderId(), productId, dto.getQuantity(), Instant.now()));

        return new StockReservationResponseDTO(dto.getOrderId(), productId, dto.getQuantity(), product.getPrice());
    }
}
