package com.flowops.controller;

import com.flowops.dto.request.UserRequests.AssignRoleRequest;
import com.flowops.dto.response.Responses.UserResponse;
import com.flowops.security.UserPrincipal;
import com.flowops.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@Tag(name = "Users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "List all users in tenant (ADMIN only)")
    public ResponseEntity<List<UserResponse>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(userService.listByTenant(principal.getTenantId()));
    }

    @PatchMapping("/role")
    @Operation(summary = "Assign role to user (ADMIN only)")
    public ResponseEntity<UserResponse> assignRole(@Valid @RequestBody AssignRoleRequest req,
                                                   @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(userService.assignRole(req, principal.getTenantId()));
    }
}
