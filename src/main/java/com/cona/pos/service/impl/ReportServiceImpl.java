package com.cona.pos.service.impl;

import com.cona.pos.common.OrderStatus;
import com.cona.pos.common.PaymentStatus;
import com.cona.pos.dto.response.BestSellerResponse;
import com.cona.pos.dto.response.ChartPointResponse;
import com.cona.pos.dto.response.ReportSummaryResponse;
import com.cona.pos.entity.Order;
import com.cona.pos.entity.OrderItem;
import com.cona.pos.exception.BadRequestException;
import com.cona.pos.exception.ValidationException;
import com.cona.pos.repository.OrderRepository;
import com.cona.pos.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Thay thế tính toán KPI/biểu đồ/top món bán chạy trước đây làm ở client
 * (mục 9.1 API_SPEC.md) — đơn {@code canceled} bị loại khỏi mọi số liệu, gộp
 * nhóm ngày/tháng theo {@code app.timezone} (không phải UTC) vì
 * {@code createdAt} lưu dạng UTC {@link Instant}. Doanh thu ({@code totalRevenue}
 * và {@code chart[].revenue}) chỉ tính đơn {@code paymentStatus=paid} **và**
 * {@code orderStatus=completed} (tiền đã thực thu, món đã giao xong);
 * {@code totalOrders}/{@code totalItems}/{@code bestSellers} vẫn tính trên mọi
 * đơn chưa huỷ, không phân biệt trạng thái thanh toán/xử lý.
 */
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private static final int MAX_DAY_RANGE = 90;
    private static final int MAX_MONTH_RANGE = 24;

    private final OrderRepository orderRepository;

    @Value("${app.timezone}")
    private String timezone;

    @Override
    public ReportSummaryResponse getSummary(String period, String from, String to) {
        if (!"day".equals(period) && !"month".equals(period)) {
            throw new BadRequestException("INVALID_REQUEST", "period phải là 'day' hoặc 'month'");
        }

        ZoneId zone = ZoneId.of(timezone);
        return "day".equals(period)
                ? buildDaySummary(zone, from, to)
                : buildMonthSummary(zone, from, to);
    }

    private ReportSummaryResponse buildDaySummary(ZoneId zone, String fromParam, String toParam) {
        LocalDate to = toParam != null ? parseLocalDate(toParam) : LocalDate.now(zone);
        LocalDate from = fromParam != null ? parseLocalDate(fromParam) : to.minusDays(6);

        if (from.isAfter(to)) {
            throw new ValidationException("VALIDATION_ERROR", "from phải trước hoặc bằng to");
        }
        if (ChronoUnit.DAYS.between(from, to) + 1 > MAX_DAY_RANGE) {
            throw new ValidationException("VALIDATION_ERROR", "Khoảng thời gian tối đa " + MAX_DAY_RANGE + " ngày");
        }

        Instant start = from.atStartOfDay(zone).toInstant();
        Instant end = to.plusDays(1).atStartOfDay(zone).toInstant();
        List<Order> orders = fetchOrders(start, end);

        List<LocalDate> buckets = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            buckets.add(d);
        }

        Map<LocalDate, Long> revenueByBucket = new LinkedHashMap<>();
        buckets.forEach(d -> revenueByBucket.put(d, 0L));
        for (Order order : orders) {
            if (!countsTowardRevenue(order)) {
                continue;
            }
            LocalDate bucket = order.getCreatedAt().atZone(zone).toLocalDate();
            revenueByBucket.merge(bucket, order.getTotal(), Long::sum);
        }

        List<ChartPointResponse> chart = buckets.stream()
                .map(d -> new ChartPointResponse(dayLabel(d), d.toString(), revenueByBucket.get(d)))
                .toList();

        return buildResponse("day", from.toString(), to.toString(), orders, chart);
    }

    private ReportSummaryResponse buildMonthSummary(ZoneId zone, String fromParam, String toParam) {
        YearMonth to = toParam != null ? parseYearMonth(toParam) : YearMonth.now(zone);
        YearMonth from = fromParam != null ? parseYearMonth(fromParam) : to.minusMonths(5);

        if (from.isAfter(to)) {
            throw new ValidationException("VALIDATION_ERROR", "from phải trước hoặc bằng to");
        }
        if (ChronoUnit.MONTHS.between(from, to) + 1 > MAX_MONTH_RANGE) {
            throw new ValidationException("VALIDATION_ERROR", "Khoảng thời gian tối đa " + MAX_MONTH_RANGE + " tháng");
        }

        Instant start = from.atDay(1).atStartOfDay(zone).toInstant();
        Instant end = to.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant();
        List<Order> orders = fetchOrders(start, end);

        List<YearMonth> buckets = new ArrayList<>();
        for (YearMonth m = from; !m.isAfter(to); m = m.plusMonths(1)) {
            buckets.add(m);
        }

        Map<YearMonth, Long> revenueByBucket = new LinkedHashMap<>();
        buckets.forEach(m -> revenueByBucket.put(m, 0L));
        for (Order order : orders) {
            if (!countsTowardRevenue(order)) {
                continue;
            }
            YearMonth bucket = YearMonth.from(order.getCreatedAt().atZone(zone));
            revenueByBucket.merge(bucket, order.getTotal(), Long::sum);
        }

        List<ChartPointResponse> chart = buckets.stream()
                .map(m -> new ChartPointResponse(monthLabel(m), m.toString(), revenueByBucket.get(m)))
                .toList();

        return buildResponse("month", from.toString(), to.toString(), orders, chart);
    }

    private static boolean countsTowardRevenue(Order order) {
        return order.getPaymentStatus() == PaymentStatus.PAID && order.getOrderStatus() == OrderStatus.COMPLETED;
    }

    private List<Order> fetchOrders(Instant start, Instant end) {
        Specification<Order> spec = (root, query, cb) -> cb.and(
                cb.greaterThanOrEqualTo(root.get("createdAt"), start),
                cb.lessThan(root.get("createdAt"), end),
                cb.notEqual(root.get("orderStatus"), OrderStatus.CANCELED));
        return orderRepository.findAll(spec);
    }

    private ReportSummaryResponse buildResponse(
            String period, String from, String to, List<Order> orders, List<ChartPointResponse> chart) {
        long totalRevenue = orders.stream()
                .filter(ReportServiceImpl::countsTowardRevenue)
                .mapToLong(Order::getTotal)
                .sum();
        int totalOrders = orders.size();
        int totalItems = orders.stream()
                .flatMap(o -> o.getItems().stream())
                .mapToInt(OrderItem::getQuantity)
                .sum();
        long avgOrder = totalOrders == 0 ? 0 : Math.round((double) totalRevenue / totalOrders);

        Map<String, Integer> countByName = new LinkedHashMap<>();
        for (Order order : orders) {
            for (OrderItem item : order.getItems()) {
                countByName.merge(item.getName(), item.getQuantity(), Integer::sum);
            }
        }
        List<BestSellerResponse> bestSellers = countByName.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .map(e -> new BestSellerResponse(e.getKey(), e.getValue()))
                .toList();

        return new ReportSummaryResponse(period, from, to, totalRevenue, totalItems, totalOrders, avgOrder, chart, bestSellers);
    }

    private LocalDate parseLocalDate(String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new BadRequestException("INVALID_REQUEST", "Tham số ngày không đúng định dạng YYYY-MM-DD");
        }
    }

    private YearMonth parseYearMonth(String value) {
        try {
            return YearMonth.parse(value);
        } catch (DateTimeParseException e) {
            throw new BadRequestException("INVALID_REQUEST", "Tham số tháng không đúng định dạng YYYY-MM");
        }
    }

    private String dayLabel(LocalDate date) {
        return switch (date.getDayOfWeek()) {
            case MONDAY -> "T2";
            case TUESDAY -> "T3";
            case WEDNESDAY -> "T4";
            case THURSDAY -> "T5";
            case FRIDAY -> "T6";
            case SATURDAY -> "T7";
            case SUNDAY -> "CN";
        };
    }

    private String monthLabel(YearMonth month) {
        return "Th" + month.getMonthValue();
    }
}