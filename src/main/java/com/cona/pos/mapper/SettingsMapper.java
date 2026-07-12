package com.cona.pos.mapper;

import com.cona.pos.dto.request.PatchSettingsRequest;
import com.cona.pos.dto.response.SettingsResponse;
import com.cona.pos.entity.StoreSettings;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SettingsMapper {

    SettingsResponse toResponse(StoreSettings settings);

    void updateEntityFromRequest(PatchSettingsRequest request, @MappingTarget StoreSettings settings);
}