package com.flowops.dto.request;

import com.flowops.domain.enums.Role;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class UserRequests {

    public record AssignRoleRequest(
            @NotNull UUID userId,
            @NotNull Role role
    ) {}
}
