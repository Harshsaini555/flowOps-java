package com.flowops.service;

import com.flowops.domain.entity.Workflow;
import com.flowops.domain.repository.WorkflowRepository;
import com.flowops.dto.request.WorkflowRequests.CreateWorkflowRequest;
import com.flowops.dto.response.Responses.WorkflowResponse;
import com.flowops.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepository;

    public WorkflowService(WorkflowRepository workflowRepository) {
        this.workflowRepository = workflowRepository;
    }

    public WorkflowResponse create(CreateWorkflowRequest req, UUID tenantId, UUID userId) {
        Workflow saved = workflowRepository.save(Workflow.builder()
                .tenantId(tenantId)
                .name(req.name())
                .description(req.description())
                .createdBy(userId)
                .build());
        return toResponse(saved);
    }

    public List<WorkflowResponse> listByTenant(UUID tenantId) {
        return workflowRepository.findAllByTenantId(tenantId).stream()
                .map(this::toResponse)
                .toList();
    }

    public WorkflowResponse getById(UUID id, UUID tenantId) {
        return toResponse(workflowRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found")));
    }

    private WorkflowResponse toResponse(Workflow w) {
        return new WorkflowResponse(w.getId(), w.getTenantId(), w.getName(), w.getDescription(),
                w.getCreatedBy(), w.getCreatedAt());
    }
}
