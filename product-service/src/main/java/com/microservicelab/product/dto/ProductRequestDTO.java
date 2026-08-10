package com.microservicelab.product.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Data;

@Data
public class ProductRequestDTO {

    @NotBlank(message = "name es obligatorio")
    private String name;

    private String description;

    @NotNull(message = "price es obligatorio")
    @Positive(message = "price debe ser mayor a 0")
    private BigDecimal price;

    @NotNull(message = "stock es obligatorio")
    @PositiveOrZero(message = "stock no puede ser negativo")
    private Integer stock;
}
