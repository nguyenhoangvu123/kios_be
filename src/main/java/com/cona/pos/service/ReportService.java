package com.cona.pos.service;

import com.cona.pos.dto.response.ReportSummaryResponse;

public interface ReportService {

    ReportSummaryResponse getSummary(String period, String from, String to);
}