package com.flowops.controller;

import com.flowops.dto.request.WorkflowRequests.CreateWorkflowRequest;
import com.flowops.dto.response.Responses.WorkflowResponse;
import com.flowops.security.UserPrincipal;
import com.flowops.service.WorkflowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/workflows")
@Tag(name = "Workflows")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping
    @Operation(summary = "Create a new workflow template")
    public ResponseEntity<WorkflowResponse> create(@Valid @RequestBody CreateWorkflowRequest req,
                                                   @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(201).body(workflowService.create(req, principal.getTenantId(), principal.getId()));
    }

    @GetMapping
    @Operation(summary = "List all workflows for the tenant")
    public ResponseEntity<List<WorkflowResponse>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(workflowService.listByTenant(principal.getTenantId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get workflow by ID")
    public ResponseEntity<WorkflowResponse> getById(@PathVariable UUID id,
                                                    @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(workflowService.getById(id, principal.getTenantId()));
    }
}
