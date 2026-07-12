package com.cona.pos.service.impl;

import com.cona.pos.common.OrderStatus;
import com.cona.pos.common.OrderType;
import com.cona.pos.common.PaymentMethod;
import com.cona.pos.common.PaymentStatus;
import com.cona.pos.dto.response.ChartPointResponse;
import com.cona.pos.dto.response.ReportSummaryResponse;
import com.cona.pos.entity.Order;
import com.cona.pos.entity.OrderItem;
import com.cona.pos.exception.BadRequestException;
import com.cona.pos.exception.ValidationException;
import com.cona.pos.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private ReportServiceImpl reportService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(reportService, "timezone", "Asia/Ho_Chi_Minh");
    }

    @Test
    void getSummary_invalidPeriod_throwsBadRequest() {
        assertThatThrownBy(() -> reportService.getSummary("week", null, null))
                .isInstanceOf(BadRequestException.class)
                .satisfies(ex -> assertThat(((BadRequestException) ex).getCode()).isEqualTo("INVALID_REQUEST"));
    }

    @Test
    void getSummary_malformedFromDate_throwsBadRequest() {
        assertThatThrownBy(() -> reportService.getSummary("day", "not-a-date", "2026-07-08"))
                .isInstanceOf(BadRequestException.class)
                .satisfies(ex -> assertThat(((BadRequestException) ex).getCode()).isEqualTo("INVALID_REQUEST"));
    }

    @Test
    void getSummary_fromAfterTo_throwsValidationException() {
        assertThatThrownBy(() -> reportService.getSummary("day", "2026-07-08", "2026-07-02"))
                .isInstanceOf(ValidationException.class)
                .satisfies(ex -> assertThat(((ValidationException) ex).getCode()).isEqualTo("VALIDATION_ERROR"));
    }

    @Test
    void getSummary_dayRangeOver90Days_throwsValidationException() {
        assertThatThrownBy(() -> reportService.getSummary("day", "2026-01-01", "2026-07-08"))
                .isInstanceOf(ValidationException.class)
                .satisfies(ex -> assertThat(((ValidationException) ex).getCode()).isEqualTo("VALIDATION_ERROR"));
    }

    @Test
    void getSummary_monthRangeOver24Months_throwsValidationException() {
        assertThatThrownBy(() -> reportService.getSummary("month", "2020-01", "2026-07"))
                .isInstanceOf(ValidationException.class)
                .satisfies(ex -> assertThat(((ValidationException) ex).getCode()).isEqualTo("VALIDATION_ERROR"));
    }

    @Test
    void getSummary_day_excludesCanceledAndComputesAggregates() {
        when(orderRepository.findAll(any(Specification.class))).thenReturn(List.of(
                order("o1", 100000L, OrderStatus.COMPLETED, PaymentStatus.PAID, "2026-07-02T09:00:00Z",
                        item("Phở bò tái", 55000, 2), item("Trà đá", 10000, 1)),
                order("o2", 50000L, OrderStatus.COMPLETED, PaymentStatus.PAID, "2026-07-04T03:00:00Z",
                        item("Phở bò tái", 50000, 1))));

        ReportSummaryResponse result = reportService.getSummary("day", "2026-07-02", "2026-07-08");

        assertThat(result.period()).isEqualTo("day");
        assertThat(result.from()).isEqualTo("2026-07-02");
        assertThat(result.to()).isEqualTo("2026-07-08");
        assertThat(result.totalOrders()).isEqualTo(2);
        assertThat(result.totalRevenue()).isEqualTo(150000L);
        assertThat(result.totalItems()).isEqualTo(4);
        assertThat(result.avgOrder()).isEqualTo(75000L);
        assertThat(result.chart()).hasSize(7);
        assertThat(result.bestSellers()).first().satisfies(b -> {
            assertThat(b.name()).isEqualTo("Phở bò tái");
            assertThat(b.count()).isEqualTo(3);
        });
    }

    @Test
    void getSummary_day_unpaidOrderExcludedFromRevenueButCountedInOrdersAndItems() {
        when(orderRepository.findAll(any(Specification.class))).thenReturn(List.of(
                order("o1", 100000L, OrderStatus.COMPLETED, PaymentStatus.PAID, "2026-07-02T09:00:00Z",
                        item("Phở bò tái", 100000, 1)),
                order("o2", 50000L, OrderStatus.PENDING, PaymentStatus.UNPAID, "2026-07-04T03:00:00Z",
                        item("Trà đá", 50000, 1))));

        ReportSummaryResponse result = reportService.getSummary("day", "2026-07-02", "2026-07-08");

        assertThat(result.totalOrders()).isEqualTo(2);
        assertThat(result.totalItems()).isEqualTo(2);
        assertThat(result.totalRevenue()).isEqualTo(100000L);
        assertThat(result.avgOrder()).isEqualTo(50000L);
        assertThat(result.bestSellers()).extracting("name").containsExactlyInAnyOrder("Phở bò tái", "Trà đá");
        assertThat(result.chart())
                .filteredOn(p -> p.date().equals("2026-07-02")).first()
                .satisfies(p -> assertThat(p.revenue()).isEqualTo(100000L));
        assertThat(result.chart())
                .filteredOn(p -> p.date().equals("2026-07-04")).first()
                .satisfies(p -> assertThat(p.revenue()).isZero());
    }

    @Test
    void getSummary_day_paidButNotCompletedOrderExcludedFromRevenue() {
        when(orderRepository.findAll(any(Specification.class))).thenReturn(List.of(
                order("o1", 100000L, OrderStatus.PREPARING, PaymentStatus.PAID, "2026-07-02T09:00:00Z",
                        item("Phở bò tái", 100000, 1))));

        ReportSummaryResponse result = reportService.getSummary("day", "2026-07-02", "2026-07-08");

        assertThat(result.totalOrders()).isEqualTo(1);
        assertThat(result.totalItems()).isEqualTo(1);
        assertThat(result.totalRevenue()).isZero();
        assertThat(result.avgOrder()).isZero();
        assertThat(result.chart()).allSatisfy(point -> assertThat(point.revenue()).isZero());
    }

    @Test
    void getSummary_day_labelsMatchVietnameseWeekdayAbbreviations() {
        when(orderRepository.findAll(any(Specification.class))).thenReturn(List.of());

        ReportSummaryResponse result = reportService.getSummary("day", "2026-07-02", "2026-07-08");

        assertThat(result.chart()).extracting(ChartPointResponse::label)
                .containsExactly("T5", "T6", "T7", "CN", "T2", "T3", "T4");
        assertThat(result.chart()).extracting(ChartPointResponse::date)
                .containsExactly("2026-07-02", "2026-07-03", "2026-07-04", "2026-07-05",
                        "2026-07-06", "2026-07-07", "2026-07-08");
        assertThat(result.chart()).allSatisfy(point -> assertThat(point.revenue()).isZero());
    }

    @Test
    void getSummary_month_labelsMatchThNFormat() {
        when(orderRepository.findAll(any(Specification.class))).thenReturn(List.of());

        ReportSummaryResponse result = reportService.getSummary("month", "2026-02", "2026-07");

        assertThat(result.period()).isEqualTo("month");
        assertThat(result.chart()).extracting(ChartPointResponse::label)
                .containsExactly("Th2", "Th3", "Th4", "Th5", "Th6", "Th7");
        assertThat(result.chart()).extracting(ChartPointResponse::date)
                .containsExactly("2026-02", "2026-03", "2026-04", "2026-05", "2026-06", "2026-07");
    }

    @Test
    void getSummary_noOrders_avgOrderIsZero() {
        when(orderRepository.findAll(any(Specification.class))).thenReturn(List.of());

        ReportSummaryResponse result = reportService.getSummary("day", "2026-07-02", "2026-07-08");

        assertThat(result.totalOrders()).isZero();
        assertThat(result.totalRevenue()).isZero();
        assertThat(result.avgOrder()).isZero();
        assertThat(result.bestSellers()).isEmpty();
    }

    private Order order(String id, long total, OrderStatus status, PaymentStatus paymentStatus, String createdAt, OrderItem... items) {
        return Order.builder()
                .id(id)
                .customerName("Khách")
                .table("Bàn 1")
                .orderType(OrderType.DINE_IN)
                .items(List.of(items))
                .total(total)
                .orderStatus(status)
                .paymentStatus(paymentStatus)
                .paymentMethod(PaymentMethod.CASH)
                .createdAt(Instant.parse(createdAt))
                .build();
    }

    private OrderItem item(String name, long price, int quantity) {
        return OrderItem.builder().productId("p").name(name).price(price).quantity(quantity).build();
    }
}