package com.microservicelab.order.mapper;

import org.mapstruct.Mapper;

import com.microservicelab.order.dto.OrderResponseDTO;
import com.microservicelab.order.model.Order;

@Mapper(componentModel = "cdi")
public interface OrderMapper {

    OrderResponseDTO toResponseDTO(Order entity);
}
