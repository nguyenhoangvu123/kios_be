package com.cona.pos.service.impl;

import com.cona.pos.entity.OrderItem;
import com.cona.pos.entity.StoreSettings;
import com.cona.pos.exception.ValidationException;
import com.cona.pos.repository.StoreSettingsRepository;
import com.cona.pos.service.PricingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderPricingServiceImplTest {

    @Mock
    private StoreSettingsRepository storeSettingsRepository;
    @Mock
    private PricingStrategy pricingStrategy;

    @InjectMocks
    private OrderPricingServiceImpl orderPricingService;

    private List<OrderItem> items;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(orderPricingService, "totalTolerance", 1L);
        items = List.of(OrderItem.builder().productId("pho-bo").name("Phở bò").price(55000).quantity(2).build());
        when(storeSettingsRepository.findById(1L))
                .thenReturn(Optional.of(StoreSettings.builder().id(1L).vatRate(8).build()));
    }

    @Test
    void calculateTotal_delegatesToStrategyWithCurrentVatRate() {
        when(pricingStrategy.calculateTotal(items, 8)).thenReturn(118800L);

        assertThat(orderPricingService.calculateTotal(items)).isEqualTo(118800L);
    }

    @Test
    void validateTotal_withinTolerance_doesNotThrow() {
        when(pricingStrategy.calculateTotal(items, 8)).thenReturn(118800L);

        orderPricingService.validateTotal(items, 118800L);
    }

    @Test
    void validateTotal_mismatch_throwsValidationException() {
        when(pricingStrategy.calculateTotal(items, 8)).thenReturn(118800L);

        assertThatThrownBy(() -> orderPricingService.validateTotal(items, 50000L))
                .isInstanceOf(ValidationException.class)
                .satisfies(ex -> assertThat(((ValidationException) ex).getCode()).isEqualTo("TOTAL_MISMATCH"));
    }
}