package com.flowops.controller;

import com.flowops.dto.request.WorkflowRequests.StartInstanceRequest;
import com.flowops.dto.response.Responses.WorkflowInstanceResponse;
import com.flowops.security.UserPrincipal;
import com.flowops.service.WorkflowInstanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/instances")
@Tag(name = "Workflow Instances")
public class WorkflowInstanceController {

    private final WorkflowInstanceService instanceService;

    public WorkflowInstanceController(WorkflowInstanceService instanceService) {
        this.instanceService = instanceService;
    }

    @PostMapping("/start")
    @Operation(summary = "Start a new workflow instance")
    public ResponseEntity<WorkflowInstanceResponse> start(@Valid @RequestBody StartInstanceRequest req,
                                                          @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(201).body(instanceService.start(req, principal.getTenantId(), principal.getId()));
    }

    @GetMapping
    @Operation(summary = "List all workflow instances for the tenant")
    public ResponseEntity<List<WorkflowInstanceResponse>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(instanceService.listByTenant(principal.getTenantId()));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve a workflow instance")
    public ResponseEntity<WorkflowInstanceResponse> approve(@PathVariable UUID id,
                                                            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(instanceService.approve(id, principal.getTenantId(), principal.getId()));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject a workflow instance")
    public ResponseEntity<WorkflowInstanceResponse> reject(@PathVariable UUID id,
                                                           @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(instanceService.reject(id, principal.getTenantId(), principal.getId()));
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "Complete a workflow instance")
    public ResponseEntity<WorkflowInstanceResponse> complete(@PathVariable UUID id,
                                                             @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(instanceService.complete(id, principal.getTenantId(), principal.getId()));
    }
}
