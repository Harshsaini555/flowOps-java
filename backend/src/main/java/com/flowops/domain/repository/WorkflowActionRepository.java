package com.flowops.domain.repository;

import com.flowops.domain.entity.WorkflowAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkflowActionRepository extends JpaRepository<WorkflowAction, UUID> {
    List<WorkflowAction> findAllByWorkflowInstanceIdOrderByTimestampAsc(UUID instanceId);
}
