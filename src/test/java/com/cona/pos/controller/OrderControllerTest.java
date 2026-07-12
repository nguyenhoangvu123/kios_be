package com.cona.pos.controller;

import com.cona.pos.common.OrderStatus;
import com.cona.pos.common.OrderType;
import com.cona.pos.common.PaymentMethod;
import com.cona.pos.common.PaymentStatus;
import com.cona.pos.dto.request.CreateOrderRequest;
import com.cona.pos.dto.request.OrderItemRequest;
import com.cona.pos.dto.request.UpdateOrderStatusRequest;
import com.cona.pos.dto.response.OrderItemResponse;
import com.cona.pos.dto.response.OrderResponse;
import com.cona.pos.entity.Order;
import com.cona.pos.exception.NotFoundException;
import com.cona.pos.exception.ValidationException;
import com.cona.pos.mapper.OrderMapper;
import com.cona.pos.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private OrderService orderService;
    @MockBean
    private OrderMapper orderMapper;

    @Test
    void getOrders_noFilters_returns200WithDefaultPaging() throws Exception {
        Order order = Order.builder().id("8f2a91").build();
        when(orderService.getOrders(isNull(), isNull(), isNull(), eq(1), eq(20)))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toResponseList(List.of(order))).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("8f2a91"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getOrders_withPageParams_returns200() throws Exception {
        Order order = Order.builder().id("8f2a91").build();
        when(orderService.getOrders(isNull(), isNull(), isNull(), eq(2), eq(10)))
                .thenReturn(new PageImpl<>(List.of(order)));
        when(orderMapper.toResponseList(List.of(order))).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/v1/orders").param("page", "2").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    void getOrder_found_returns200() throws Exception {
        Order order = Order.builder().id("8f2a91").build();
        when(orderService.getOrder("8f2a91")).thenReturn(order);
        when(orderMapper.toResponse(order)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/orders/8f2a91"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderStatus").value("pending"));
    }

    @Test
    void getOrder_notFound_returns404() throws Exception {
        when(orderService.getOrder("ghost")).thenThrow(new NotFoundException("Không tìm thấy đơn hàng"));

        mockMvc.perform(get("/api/v1/orders/ghost"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }

    @Test
    void createOrder_success_returns201() throws Exception {
        CreateOrderRequest request = new CreateOrderRequest(
                "Anh Tuấn", "Bàn 5", OrderType.DINE_IN,
                List.of(new OrderItemRequest("pho-bo", "Phở bò tái", 55000, 2, "Ít cay")),
                118800L, PaymentMethod.CASH);
        Order created = Order.builder().id("8f2a91").build();
        when(orderService.createOrder(any(CreateOrderRequest.class))).thenReturn(created);
        when(orderMapper.toResponse(created)).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/orders")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("8f2a91"));
    }

    @Test
    void createOrder_emptyCart_returns422() throws Exception {
        CreateOrderRequest request = new CreateOrderRequest(
                "", "Bàn 5", OrderType.DINE_IN, List.of(), 0L, PaymentMethod.CASH);
        when(orderService.createOrder(any(CreateOrderRequest.class)))
                .thenThrow(new ValidationException("EMPTY_CART", "Chưa có món nào trong đơn"));

        mockMvc.perform(post("/api/v1/orders")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error.code").value("EMPTY_CART"));
    }

    @Test
    void updateOrderStatus_invalidEnumValue_returns400() throws Exception {
        mockMvc.perform(patch("/api/v1/orders/8f2a91/status")
                        .contentType("application/json")
                        .content("{\"orderStatus\":\"khong-hop-le\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_REQUEST"));
    }

    @Test
    void updateOrderStatus_success_returns200() throws Exception {
        Order updated = Order.builder().id("8f2a91").orderStatus(OrderStatus.PREPARING).build();
        when(orderService.updateOrderStatus(eq("8f2a91"), eq(OrderStatus.PREPARING))).thenReturn(updated);
        when(orderMapper.toResponse(updated)).thenReturn(sampleResponse());

        mockMvc.perform(patch("/api/v1/orders/8f2a91/status")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new UpdateOrderStatusRequest(OrderStatus.PREPARING))))
                .andExpect(status().isOk());
    }

    @Test
    void deleteOrder_success_returns204() throws Exception {
        mockMvc.perform(delete("/api/v1/orders/8f2a91"))
                .andExpect(status().isNoContent());

        verify(orderService).deleteOrder("8f2a91");
    }

    @Test
    void deleteOrder_notFound_returns404() throws Exception {
        doThrow(new NotFoundException("Không tìm thấy đơn hàng")).when(orderService).deleteOrder("ghost");

        mockMvc.perform(delete("/api/v1/orders/ghost"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }

    private OrderResponse sampleResponse() {
        return new OrderResponse(
                "8f2a91", "Anh Tuấn", "Bàn 5", OrderType.DINE_IN,
                List.of(new OrderItemResponse("pho-bo", "Phở bò tái", 55000, 2, "Ít cay")),
                118800L, OrderStatus.PENDING, PaymentStatus.UNPAID, PaymentMethod.CASH,
                Instant.parse("2026-07-06T09:24:00Z"));
    }
}