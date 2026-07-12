package com.cona.pos.mapper;

import com.cona.pos.dto.request.CreateOrderRequest;
import com.cona.pos.dto.request.OrderItemRequest;
import com.cona.pos.dto.response.OrderItemResponse;
import com.cona.pos.dto.response.OrderResponse;
import com.cona.pos.entity.Order;
import com.cona.pos.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "orderStatus", ignore = true)
    @Mapping(target = "paymentStatus", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Order toEntity(CreateOrderRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "productId", source = "id")
    OrderItem toItemEntity(OrderItemRequest request);

    List<OrderItem> toItemEntities(List<OrderItemRequest> requests);

    @Mapping(target = "id", source = "productId")
    OrderItemResponse toItemResponse(OrderItem item);

    OrderResponse toResponse(Order order);

    List<OrderResponse> toResponseList(List<Order> orders);
}