package com.smartstore.mapper;

import com.smartstore.dto.response.OrderResponse;
import com.smartstore.entity.Order;
import com.smartstore.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderResponse toResponse(Order order);

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(expression = "java(item.getSubtotal())", target = "subtotal")
    OrderResponse.OrderItemResponse toItemResponse(OrderItem item);
}
