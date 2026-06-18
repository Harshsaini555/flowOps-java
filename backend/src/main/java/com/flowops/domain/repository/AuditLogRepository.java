package com.flowops.domain.repository;

import com.flowops.domain.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    List<AuditLog> findAllByTenantIdOrderByTimestampDesc(UUID tenantId);
}
