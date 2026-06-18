package com.flowops.domain.repository;

import com.flowops.domain.entity.WorkflowInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, UUID> {

    @Query("""
            SELECT wi FROM WorkflowInstance wi
            JOIN Workflow w ON w.id = wi.workflowId
            WHERE w.tenantId = :tenantId
            """)
    List<WorkflowInstance> findAllByTenantId(UUID tenantId);

    @Query("""
            SELECT wi FROM WorkflowInstance wi
            JOIN Workflow w ON w.id = wi.workflowId
            WHERE wi.id = :id AND w.tenantId = :tenantId
            """)
    Optional<WorkflowInstance> findByIdAndTenantId(UUID id, UUID tenantId);
}
