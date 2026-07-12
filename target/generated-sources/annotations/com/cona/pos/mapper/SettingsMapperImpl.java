package com.cona.pos.mapper;

import com.cona.pos.dto.request.PatchSettingsRequest;
import com.cona.pos.dto.response.SettingsResponse;
import com.cona.pos.entity.StoreSettings;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-12T21:25:01+0700",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.11 (Microsoft)"
)
@Component
public class SettingsMapperImpl implements SettingsMapper {

    @Override
    public SettingsResponse toResponse(StoreSettings settings) {
        if ( settings == null ) {
            return null;
        }

        int vatRate = 0;
        String storeName = null;
        String storeTagline = null;
        String storeAddress = null;
        String storeTaxCode = null;
        String storePhone = null;

        vatRate = settings.getVatRate();
        storeName = settings.getStoreName();
        storeTagline = settings.getStoreTagline();
        storeAddress = settings.getStoreAddress();
        storeTaxCode = settings.getStoreTaxCode();
        storePhone = settings.getStorePhone();

        SettingsResponse settingsResponse = new SettingsResponse( vatRate, storeName, storeTagline, storeAddress, storeTaxCode, storePhone );

        return settingsResponse;
    }

    @Override
    public void updateEntityFromRequest(PatchSettingsRequest request, StoreSettings settings) {
        if ( request == null ) {
            return;
        }

        if ( request.vatRate() != null ) {
            settings.setVatRate( request.vatRate() );
        }
        if ( request.storeName() != null ) {
            settings.setStoreName( request.storeName() );
        }
        if ( request.storeTagline() != null ) {
            settings.setStoreTagline( request.storeTagline() );
        }
        if ( request.storeAddress() != null ) {
            settings.setStoreAddress( request.storeAddress() );
        }
        if ( request.storeTaxCode() != null ) {
            settings.setStoreTaxCode( request.storeTaxCode() );
        }
        if ( request.storePhone() != null ) {
            settings.setStorePhone( request.storePhone() );
        }
    }
}
