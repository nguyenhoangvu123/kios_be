package com.cona.pos.dto.request;

import com.cona.pos.common.PaymentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdatePaymentStatusRequest(@NotNull PaymentStatus paymentStatus) {
}