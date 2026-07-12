package com.cona.pos.config;

import com.cona.pos.common.OrderStatus;
import com.cona.pos.common.PaymentStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;

/**
 * Spring's mặc định convert query-param -> enum dùng Enum.valueOf() (khớp
 * đúng tên hằng số, vd "PENDING"), trong khi API_SPEC.md dùng giá trị chữ
 * thường (vd "pending") giống hệt JSON body — nên cần converter riêng dùng
 * chung logic fromValue() với Jackson.
 *
 * Dùng class cụ thể (không phải lambda/method reference) vì Spring cần đọc
 * generic type <S,T> qua reflection lúc đăng ký converter — lambda bị type
 * erasure nên Spring không xác định được, làm context khởi động thất bại.
 */
@Configuration
public class QueryParamEnumConverters {

    @Bean
    public Converter<String, OrderStatus> orderStatusConverter() {
        return new OrderStatusConverter();
    }

    @Bean
    public Converter<String, PaymentStatus> paymentStatusConverter() {
        return new PaymentStatusConverter();
    }

    static class OrderStatusConverter implements Converter<String, OrderStatus> {
        @Override
        public OrderStatus convert(String source) {
            return OrderStatus.fromValue(source);
        }
    }

    static class PaymentStatusConverter implements Converter<String, PaymentStatus> {
        @Override
        public PaymentStatus convert(String source) {
            return PaymentStatus.fromValue(source);
        }
    }
}