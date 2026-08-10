package com.microservicelab.product.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import com.microservicelab.product.dto.ProductRequestDTO;
import com.microservicelab.product.dto.ProductResponseDTO;
import com.microservicelab.product.model.Product;

@Mapper(componentModel = "cdi")
public interface ProductMapper {

    Product toEntity(ProductRequestDTO dto);

    ProductResponseDTO toResponseDTO(Product entity);

    void updateEntityFromDto(ProductRequestDTO dto, @MappingTarget Product entity);
}
