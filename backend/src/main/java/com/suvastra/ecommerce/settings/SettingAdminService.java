package com.suvastra.ecommerce.settings;

import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.settings.dto.SettingRequest;
import com.suvastra.ecommerce.settings.dto.SettingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SettingAdminService {

    private final SettingRepository settingRepository;
    private final SettingMapper settingMapper;

    @Transactional(readOnly = true)
    public List<SettingResponse> listAll() {
        return settingRepository.findAll().stream().map(settingMapper::toResponse).toList();
    }

    @Transactional
    public SettingResponse upsert(SettingRequest request) {
        Setting setting = settingRepository.findBySettingKey(request.getSettingKey())
                .orElseGet(() -> Setting.builder().settingKey(request.getSettingKey()).build());
        setting.setSettingValue(request.getSettingValue());
        if (request.getDescription() != null) {
            setting.setDescription(request.getDescription());
        }
        return settingMapper.toResponse(settingRepository.save(setting));
    }

    @Transactional
    public void delete(Long id) {
        if (!settingRepository.existsById(id)) {
            throw ResourceNotFoundException.of("Setting", "id", id);
        }
        settingRepository.deleteById(id);
    }
}
