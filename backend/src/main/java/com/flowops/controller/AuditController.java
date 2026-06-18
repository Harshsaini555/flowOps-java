package com.flowops.controller;

import com.flowops.dto.response.Responses.AuditLogResponse;
import com.flowops.security.UserPrincipal;
import com.flowops.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/audit")
@Tag(name = "Audit Logs")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    @Operation(summary = "Get audit log history for the tenant")
    public ResponseEntity<List<AuditLogResponse>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(auditService.getByTenant(principal.getTenantId()));
    }
}
