package com.cona.pos.controller;

import com.cona.pos.dto.request.PatchSettingsRequest;
import com.cona.pos.dto.response.SettingsResponse;
import com.cona.pos.entity.StoreSettings;
import com.cona.pos.mapper.SettingsMapper;
import com.cona.pos.service.SettingsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SettingsController.class)
@AutoConfigureMockMvc(addFilters = false)
class SettingsControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private SettingsService settingsService;
    @MockBean
    private SettingsMapper settingsMapper;

    @Test
    void getSettings_returns200() throws Exception {
        StoreSettings settings = StoreSettings.builder().id(1L).vatRate(8).storeName("Cô Na").build();
        when(settingsService.getSettings()).thenReturn(settings);
        when(settingsMapper.toResponse(settings))
                .thenReturn(new SettingsResponse(8, "Cô Na", null, null, null, null));

        mockMvc.perform(get("/api/v1/settings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vatRate").value(8))
                .andExpect(jsonPath("$.storeName").value("Cô Na"));
    }

    @Test
    void updateSettings_invalidVatRate_returns422() throws Exception {
        mockMvc.perform(patch("/api/v1/settings")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new PatchSettingsRequest(150, null, null, null, null, null))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void updateSettings_success_returns200() throws Exception {
        StoreSettings updated = StoreSettings.builder().id(1L).vatRate(10).storeName("Cô Na").build();
        when(settingsService.updateSettings(any(PatchSettingsRequest.class))).thenReturn(updated);
        when(settingsMapper.toResponse(updated))
                .thenReturn(new SettingsResponse(10, "Cô Na", null, null, null, null));

        mockMvc.perform(patch("/api/v1/settings")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new PatchSettingsRequest(10, null, null, null, null, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vatRate").value(10));
    }
}