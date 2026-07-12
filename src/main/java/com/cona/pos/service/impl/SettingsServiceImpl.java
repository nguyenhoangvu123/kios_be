package com.cona.pos.service.impl;

import com.cona.pos.dto.request.PatchSettingsRequest;
import com.cona.pos.entity.StoreSettings;
import com.cona.pos.exception.NotFoundException;
import com.cona.pos.mapper.SettingsMapper;
import com.cona.pos.repository.StoreSettingsRepository;
import com.cona.pos.service.SettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Chỉ có duy nhất 1 row settings (id cố định, seed sẵn ở V2 migration) —
 * mục 7 API_SPEC.md, không có endpoint tạo mới.
 */
@Service
@RequiredArgsConstructor
public class SettingsServiceImpl implements SettingsService {

    private static final Long SETTINGS_ID = 1L;

    private final StoreSettingsRepository storeSettingsRepository;
    private final SettingsMapper settingsMapper;

    // key cố định "singleton" cho cả 2 annotation bên dưới: getSettings() không
    // có tham số (key mặc định = SimpleKey.EMPTY) còn updateSettings() có tham số
    // request (key mặc định sẽ tính theo request, KHÁC EMPTY) — nếu không ép cùng
    // 1 key rõ ràng, @CachePut sẽ ghi vào 1 entry cache khác, còn @Cacheable vẫn
    // đọc entry cũ mãi mãi (bug đã xảy ra: sửa Cài Đặt xong đọc lại vẫn thấy giá
    // trị trước khi sửa).
    private static final String SETTINGS_CACHE_KEY = "'singleton'";

    @Override
    @Cacheable(cacheNames = "settings", key = SETTINGS_CACHE_KEY)
    public StoreSettings getSettings() {
        return findSettings();
    }

    // @CachePut (không phải @CacheEvict): ghi thẳng kết quả mới vào cache thay vì
    // xoá rồi chờ lần GET tiếp theo tự nạp lại — settings được đọc ở gần như mọi
    // trang (Sidebar/MobileTopBar/SalesPage...), nên tránh 1 lượt cache-miss thừa
    // ngay sau khi Cài Đặt vừa lưu.
    @Override
    @CachePut(cacheNames = "settings", key = SETTINGS_CACHE_KEY)
    public StoreSettings updateSettings(PatchSettingsRequest request) {
        StoreSettings settings = findSettings();
        settingsMapper.updateEntityFromRequest(request, settings);
        return storeSettingsRepository.save(settings);
    }

    private StoreSettings findSettings() {
        return storeSettingsRepository.findById(SETTINGS_ID)
                .orElseThrow(() -> new NotFoundException("Chưa cấu hình cửa hàng"));
    }
}