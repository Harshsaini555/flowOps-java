package com.flowops.domain.repository;

import com.flowops.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmailAndTenantId(String email, UUID tenantId);
    Optional<User> findByEmail(String email);
    List<User> findAllByTenantId(UUID tenantId);
    boolean existsByEmailAndTenantId(String email, UUID tenantId);
}
