package com.flowops.dto.response;

import com.flowops.domain.enums.*;

import java.time.Instant;
import java.util.UUID;

public class Responses {

    public record AuthResponse(String accessToken, String refreshToken) {}

    public record UserResponse(UUID id, UUID tenantId, String firstName, String lastName, String email, Role role, Instant createdAt) {}

    public record WorkflowResponse(UUID id, UUID tenantId, String name, String description, UUID createdBy, Instant createdAt) {}

    public record WorkflowInstanceResponse(UUID id, UUID workflowId, UUID initiatedBy, WorkflowState currentState, InstanceStatus status, Instant createdAt) {}

    public record WorkflowActionResponse(UUID id, UUID workflowInstanceId, String action, WorkflowState fromState, WorkflowState toState, UUID performedBy, Instant timestamp) {}

    public record AuditLogResponse(UUID id, UUID tenantId, String entityType, UUID entityId, String action, String actor, Instant timestamp) {}

    public record NotificationResponse(UUID id, UUID tenantId, UUID recipientId, String title, String message, boolean readStatus, Instant createdAt) {}

    public record ErrorResponse(Instant timestamp, int status, String error, String message) {}
}
