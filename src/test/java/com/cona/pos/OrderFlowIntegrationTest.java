package com.cona.pos;

import com.cona.pos.dto.request.CreateOrderRequest;
import com.cona.pos.dto.request.LoginRequest;
import com.cona.pos.dto.request.OrderItemRequest;
import com.cona.pos.dto.request.UpdateOrderStatusRequest;
import com.cona.pos.dto.request.UpdatePaymentStatusRequest;
import com.cona.pos.common.OrderType;
import com.cona.pos.common.PaymentMethod;
import com.cona.pos.common.OrderStatus;
import com.cona.pos.common.PaymentStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test end-to-end với DB thật (Testcontainers Postgres, chạy
 * Flyway thật) cho luồng quan trọng nhất: đăng nhập → tạo đơn (tính tiền) →
 * đổi trạng thái xử lý/thanh toán — theo yêu cầu Testing trong CLAUDE.md.
 */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class OrderFlowIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("jwt.secret", () -> "integration-test-secret-key-minimum-32-bytes!!");
    }

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getOrders_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fullOrderLifecycle_loginCreateUpdateStatusAndPayment() throws Exception {
        String token = login();

        OrderItemRequest item = new OrderItemRequest("pho-bo", "Phở bò tái", 55000, 2, "Ít cay");
        CreateOrderRequest createRequest = new CreateOrderRequest(
                "Anh Tuấn", "Bàn 5", OrderType.DINE_IN, List.of(item), 118800L, PaymentMethod.CASH);

        String createResponseJson = mockMvc.perform(post("/api/v1/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(118800))
                .andExpect(jsonPath("$.orderStatus").value("pending"))
                .andExpect(jsonPath("$.paymentStatus").value("unpaid"))
                .andReturn().getResponse().getContentAsString();

        String orderId = objectMapper.readTree(createResponseJson).get("id").asText();

        mockMvc.perform(patch("/api/v1/orders/" + orderId + "/status")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new UpdateOrderStatusRequest(OrderStatus.PREPARING))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderStatus").value("preparing"));

        mockMvc.perform(patch("/api/v1/orders/" + orderId + "/payment-status")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new UpdatePaymentStatusRequest(PaymentStatus.PAID))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("paid"));

        mockMvc.perform(get("/api/v1/orders/" + orderId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderStatus").value("preparing"))
                .andExpect(jsonPath("$.paymentStatus").value("paid"));
    }

    @Test
    void createOrder_totalMismatch_returns422() throws Exception {
        String token = login();

        OrderItemRequest item = new OrderItemRequest("pho-bo", "Phở bò tái", 55000, 2, "Ít cay");
        CreateOrderRequest createRequest = new CreateOrderRequest(
                "Anh Tuấn", "Bàn 5", OrderType.DINE_IN, List.of(item), 1L, PaymentMethod.CASH);

        mockMvc.perform(post("/api/v1/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error.code").value("TOTAL_MISMATCH"));
    }

    private String login() throws Exception {
        String responseJson = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin", "123456"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(responseJson).get("token").asText();
    }
}