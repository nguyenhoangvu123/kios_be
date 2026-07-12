package com.cona.pos.dto.request;

import com.cona.pos.common.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(@NotNull OrderStatus orderStatus) {
}