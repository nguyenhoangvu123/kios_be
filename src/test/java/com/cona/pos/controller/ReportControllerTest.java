package com.cona.pos.controller;

import com.cona.pos.dto.response.BestSellerResponse;
import com.cona.pos.dto.response.ChartPointResponse;
import com.cona.pos.dto.response.ReportSummaryResponse;
import com.cona.pos.exception.BadRequestException;
import com.cona.pos.exception.ValidationException;
import com.cona.pos.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ReportController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private ReportService reportService;

    @Test
    void getSummary_day_returns200() throws Exception {
        ReportSummaryResponse response = new ReportSummaryResponse(
                "day", "2026-07-02", "2026-07-08",
                12650000L, 284, 96, 131770L,
                List.of(new ChartPointResponse("T5", "2026-07-02", 1450000L)),
                List.of(new BestSellerResponse("Phở bò tái", 183)));
        when(reportService.getSummary(eq("day"), eq("2026-07-02"), eq("2026-07-08"))).thenReturn(response);

        mockMvc.perform(get("/api/v1/reports/summary")
                        .param("period", "day")
                        .param("from", "2026-07-02")
                        .param("to", "2026-07-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.period").value("day"))
                .andExpect(jsonPath("$.totalRevenue").value(12650000))
                .andExpect(jsonPath("$.chart[0].label").value("T5"))
                .andExpect(jsonPath("$.bestSellers[0].name").value("Phở bò tái"));
    }

    @Test
    void getSummary_noParams_delegatesWithNulls() throws Exception {
        ReportSummaryResponse response = new ReportSummaryResponse(
                "day", "2026-07-02", "2026-07-08", 0L, 0, 0, 0L, List.of(), List.of());
        when(reportService.getSummary(isNull(), isNull(), isNull())).thenReturn(response);

        mockMvc.perform(get("/api/v1/reports/summary"))
                .andExpect(status().isOk());
    }

    @Test
    void getSummary_invalidPeriod_returns400() throws Exception {
        when(reportService.getSummary(eq("week"), isNull(), isNull()))
                .thenThrow(new BadRequestException("INVALID_REQUEST", "period phải là 'day' hoặc 'month'"));

        mockMvc.perform(get("/api/v1/reports/summary").param("period", "week"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_REQUEST"));
    }

    @Test
    void getSummary_fromAfterTo_returns422() throws Exception {
        when(reportService.getSummary(eq("day"), eq("2026-07-08"), eq("2026-07-02")))
                .thenThrow(new ValidationException("VALIDATION_ERROR", "from phải trước hoặc bằng to"));

        mockMvc.perform(get("/api/v1/reports/summary")
                        .param("period", "day")
                        .param("from", "2026-07-08")
                        .param("to", "2026-07-02"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }
}