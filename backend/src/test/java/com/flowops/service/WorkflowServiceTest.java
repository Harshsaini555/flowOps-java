package com.flowops.service;

import com.flowops.domain.entity.Workflow;
import com.flowops.domain.repository.WorkflowRepository;
import com.flowops.dto.request.WorkflowRequests.CreateWorkflowRequest;
import com.flowops.dto.response.Responses.WorkflowResponse;
import com.flowops.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkflowServiceTest {

    @Mock WorkflowRepository workflowRepository;
    @InjectMocks WorkflowService workflowService;

    private final UUID tenantId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    @Test
    void create_shouldSaveAndReturnWorkflow() {
        CreateWorkflowRequest req = new CreateWorkflowRequest("Leave Approval", "Standard leave flow");
        Workflow saved = Workflow.builder().id(UUID.randomUUID()).tenantId(tenantId)
                .name("Leave Approval").description("Standard leave flow").createdBy(userId).build();

        when(workflowRepository.save(any())).thenReturn(saved);

        WorkflowResponse response = workflowService.create(req, tenantId, userId);

        assertThat(response.name()).isEqualTo("Leave Approval");
        assertThat(response.tenantId()).isEqualTo(tenantId);
    }

    @Test
    void listByTenant_shouldReturnWorkflowsForTenant() {
        Workflow w = Workflow.builder().id(UUID.randomUUID()).tenantId(tenantId).name("Flow").createdBy(userId).build();
        when(workflowRepository.findAllByTenantId(tenantId)).thenReturn(List.of(w));

        List<WorkflowResponse> result = workflowService.listByTenant(tenantId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Flow");
    }

    @Test
    void getById_shouldThrowNotFound_whenWorkflowNotInTenant() {
        when(workflowRepository.findByIdAndTenantId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workflowService.getById(UUID.randomUUID(), tenantId))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
