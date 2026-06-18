package com.flowops.service;

import com.flowops.domain.entity.AuditLog;
import com.flowops.domain.repository.AuditLogRepository;
import com.flowops.dto.response.Responses.AuditLogResponse;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void record(UUID tenantId, String entityType, UUID entityId, String action, String actor) {
        auditLogRepository.save(AuditLog.builder()
                .tenantId(tenantId)
                .entityType(entityType)
                .entityId(entityId)
                .action(action)
                .actor(actor)
                .timestamp(Instant.now())
                .build());
    }

    public List<AuditLogResponse> getByTenant(UUID tenantId) {
        return auditLogRepository.findAllByTenantIdOrderByTimestampDesc(tenantId).stream()
                .map(a -> new AuditLogResponse(a.getId(), a.getTenantId(), a.getEntityType(),
                        a.getEntityId(), a.getAction(), a.getActor(), a.getTimestamp()))
                .toList();
    }
}
