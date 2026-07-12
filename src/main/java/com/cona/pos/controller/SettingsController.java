package com.cona.pos.controller;

import com.cona.pos.dto.request.PatchSettingsRequest;
import com.cona.pos.dto.response.SettingsResponse;
import com.cona.pos.mapper.SettingsMapper;
import com.cona.pos.service.SettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final SettingsService settingsService;
    private final SettingsMapper settingsMapper;

    @GetMapping
    public ResponseEntity<SettingsResponse> getSettings() {
        return ResponseEntity.ok(settingsMapper.toResponse(settingsService.getSettings()));
    }

    @PatchMapping
    public ResponseEntity<SettingsResponse> updateSettings(@Valid @RequestBody PatchSettingsRequest request) {
        return ResponseEntity.ok(settingsMapper.toResponse(settingsService.updateSettings(request)));
    }
}