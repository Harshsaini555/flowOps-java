package com.flowops.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public class WorkflowRequests {

    public record CreateWorkflowRequest(
            @NotBlank @Size(max = 255) String name,
            @Size(max = 1000) String description
    ) {}

    public record StartInstanceRequest(
            @NotNull UUID workflowId
    ) {}
}
