package com.suvastra.ecommerce.settings;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/** Typed read helpers over the key/value settings table. Full admin CRUD lives in the Settings Management module. */
@Service
@RequiredArgsConstructor
public class SettingsQueryService {

    private final SettingRepository settingRepository;

    @Transactional(readOnly = true)
    public String getString(String key, String defaultValue) {
        return settingRepository.findBySettingKey(key)
                .map(Setting::getSettingValue)
                .filter(v -> v != null && !v.isBlank())
                .orElse(defaultValue);
    }

    @Transactional(readOnly = true)
    public BigDecimal getBigDecimal(String key, BigDecimal defaultValue) {
        return settingRepository.findBySettingKey(key)
                .map(Setting::getSettingValue)
                .filter(v -> v != null && !v.isBlank())
                .map(BigDecimal::new)
                .orElse(defaultValue);
    }
}
