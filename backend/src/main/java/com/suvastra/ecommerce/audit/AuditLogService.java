package com.suvastra.ecommerce.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suvastra.ecommerce.audit.dto.AuditLogResponse;
import com.suvastra.ecommerce.common.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void record(Long userId, String action, String entityType, Long entityId, Object oldValue, Object newValue) {
        try {
            auditLogRepository.save(AuditLog.builder()
                    .userId(userId)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .oldValueJson(oldValue != null ? objectMapper.writeValueAsString(oldValue) : null)
                    .newValueJson(newValue != null ? objectMapper.writeValueAsString(newValue) : null)
                    .build());
        } catch (Exception e) {
            log.warn("Failed to record audit log for {}#{}: {}", entityType, entityId, e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponse> search(String entityType, Pageable pageable) {
        Page<AuditLog> page = (entityType == null || entityType.isBlank())
                ? auditLogRepository.findAllByOrderByCreatedAtDesc(pageable)
                : auditLogRepository.findByEntityTypeOrderByCreatedAtDesc(entityType, pageable);
        return PageResponse.from(page, page.getContent().stream().map(this::toResponse).toList());
    }

    private AuditLogResponse toResponse(AuditLog log) {
        return AuditLogResponse.builder()
                .id(log.getId())
                .userId(log.getUserId())
                .action(log.getAction())
                .entityType(log.getEntityType())
                .entityId(log.getEntityId())
                .oldValueJson(log.getOldValueJson())
                .newValueJson(log.getNewValueJson())
                .ipAddress(log.getIpAddress())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
