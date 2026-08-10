package com.microservicelab.product.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.microservicelab.product.dto.StockReservationRequestDTO;
import com.microservicelab.product.dto.StockReservationResponseDTO;
import com.microservicelab.product.exception.ProductException;
import com.microservicelab.product.mapper.ProductMapperImpl;
import com.microservicelab.product.model.Product;
import com.microservicelab.product.model.StockReservation;
import com.microservicelab.product.repository.ProductRepository;
import com.microservicelab.product.repository.StockReservationRepository;

/**
 * Unit test puro (sin contexto Quarkus): repositorios mockeados, mapper real
 * generado por MapStruct instanciado a mano. Rápido, prueba solo la lógica
 * de negocio de ProductService.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockReservationRepository reservationRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, reservationRepository, new ProductMapperImpl());
    }

    @Test
    void findById_lanzaExcepcion_cuandoProductoNoExiste() {
        when(productRepository.findActiveById(1L)).thenReturn(Optional.empty());

        ProductException ex = assertThrows(ProductException.class, () -> productService.findById(1L));
        assertEquals(404, ex.getStatus().getStatusCode());
    }

    @Test
    void reserveStock_lanzaConflict_cuandoStockInsuficiente() {
        Product product = new Product(1L, "Mouse", "óptico", BigDecimal.TEN, 2, true);
        when(reservationRepository.findByOrderId(99L)).thenReturn(Optional.empty());
        when(productRepository.findActiveById(1L)).thenReturn(Optional.of(product));

        StockReservationRequestDTO dto = new StockReservationRequestDTO();
        dto.setOrderId(99L);
        dto.setQuantity(5);

        ProductException ex = assertThrows(ProductException.class, () -> productService.reserveStock(1L, dto));
        assertEquals(409, ex.getStatus().getStatusCode());
    }

    @Test
    void reserveStock_esIdempotente_cuandoOrderIdYaFueReservado() {
        StockReservation existing = new StockReservation(1L, 99L, 1L, 3, Instant.now());
        Product product = new Product(1L, "Mouse", "óptico", BigDecimal.TEN, 2, true);
        when(reservationRepository.findByOrderId(99L)).thenReturn(Optional.of(existing));
        when(productRepository.findByIdOptional(1L)).thenReturn(Optional.of(product));

        StockReservationRequestDTO dto = new StockReservationRequestDTO();
        dto.setOrderId(99L);
        dto.setQuantity(3);

        StockReservationResponseDTO result = productService.reserveStock(1L, dto);

        assertEquals(3, result.getQuantity());
        // No se vuelve a tocar el stock: la reserva ya existía para ese orderId.
        verify(productRepository, never()).persist(any(Product.class));
    }
}
