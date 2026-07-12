package com.cona.pos.service;

import com.cona.pos.dto.request.PatchSettingsRequest;
import com.cona.pos.entity.StoreSettings;

public interface SettingsService {

    StoreSettings getSettings();

    StoreSettings updateSettings(PatchSettingsRequest request);
}