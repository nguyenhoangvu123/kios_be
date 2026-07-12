package com.cona.pos.service.impl;

import com.cona.pos.dto.request.PatchSettingsRequest;
import com.cona.pos.entity.StoreSettings;
import com.cona.pos.exception.NotFoundException;
import com.cona.pos.mapper.SettingsMapper;
import com.cona.pos.repository.StoreSettingsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SettingsServiceImplTest {

    @Mock
    private StoreSettingsRepository storeSettingsRepository;
    @Mock
    private SettingsMapper settingsMapper;

    @InjectMocks
    private SettingsServiceImpl settingsService;

    @Test
    void getSettings_returnsSingleRow() {
        StoreSettings settings = StoreSettings.builder().id(1L).vatRate(8).storeName("Cô Na").build();
        when(storeSettingsRepository.findById(1L)).thenReturn(Optional.of(settings));

        assertThat(settingsService.getSettings()).isEqualTo(settings);
    }

    @Test
    void getSettings_missingRow_throwsNotFound() {
        when(storeSettingsRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> settingsService.getSettings()).isInstanceOf(NotFoundException.class);
    }

    @Test
    void updateSettings_appliesPartialPatch() {
        StoreSettings settings = StoreSettings.builder().id(1L).vatRate(8).storeName("Cô Na").build();
        when(storeSettingsRepository.findById(1L)).thenReturn(Optional.of(settings));
        when(storeSettingsRepository.save(any(StoreSettings.class))).thenAnswer(inv -> inv.getArgument(0));

        PatchSettingsRequest request = new PatchSettingsRequest(10, null, null, null, null, null);
        settingsService.updateSettings(request);

        verify(settingsMapper).updateEntityFromRequest(request, settings);
        verify(storeSettingsRepository).save(settings);
    }
}