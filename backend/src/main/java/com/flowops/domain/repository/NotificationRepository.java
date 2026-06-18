package com.flowops.domain.repository;

import com.flowops.domain.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findAllByTenantIdAndRecipientIdOrderByCreatedAtDesc(UUID tenantId, UUID recipientId);
}
