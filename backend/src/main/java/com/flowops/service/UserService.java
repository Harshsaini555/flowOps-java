package com.flowops.service;

import com.flowops.domain.entity.User;
import com.flowops.domain.repository.UserRepository;
import com.flowops.dto.request.UserRequests.AssignRoleRequest;
import com.flowops.dto.response.Responses.UserResponse;
import com.flowops.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponse> listByTenant(UUID tenantId) {
        return userRepository.findAllByTenantId(tenantId).stream()
                .map(this::toResponse)
                .toList();
    }

    public UserResponse getById(UUID id, UUID tenantId) {
        return toResponse(findInTenant(id, tenantId));
    }

    @Transactional
    public UserResponse assignRole(AssignRoleRequest req, UUID tenantId) {
        User user = findInTenant(req.userId(), tenantId);
        user.setRole(req.role());
        return toResponse(userRepository.save(user));
    }

    private User findInTenant(UUID id, UUID tenantId) {
        return userRepository.findById(id)
                .filter(u -> u.getTenantId().equals(tenantId))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getTenantId(), u.getFirstName(), u.getLastName(),
                u.getEmail(), u.getRole(), u.getCreatedAt());
    }
}
