package com.flowops.domain.repository;

import com.flowops.domain.entity.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkflowRepository extends JpaRepository<Workflow, UUID> {
    List<Workflow> findAllByTenantId(UUID tenantId);
    Optional<Workflow> findByIdAndTenantId(UUID id, UUID tenantId);
}
