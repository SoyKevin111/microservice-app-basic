package com.microservicelab.product.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockReservationResponseDTO {

    private Long orderId;
    private Long productId;
    private Integer quantity;
    private BigDecimal unitPrice;
}
