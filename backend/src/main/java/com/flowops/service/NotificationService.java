package com.flowops.service;

import com.flowops.domain.entity.Notification;
import com.flowops.domain.repository.NotificationRepository;
import com.flowops.dto.response.Responses.NotificationResponse;
import com.flowops.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void create(UUID tenantId, UUID recipientId, String title, String message) {
        notificationRepository.save(Notification.builder()
                .tenantId(tenantId)
                .recipientId(recipientId)
                .title(title)
                .message(message)
                .build());
    }

    public List<NotificationResponse> list(UUID tenantId, UUID recipientId) {
        return notificationRepository
                .findAllByTenantIdAndRecipientIdOrderByCreatedAtDesc(tenantId, recipientId)
                .stream()
                .map(n -> new NotificationResponse(n.getId(), n.getTenantId(), n.getRecipientId(),
                        n.getTitle(), n.getMessage(), n.isReadStatus(), n.getCreatedAt()))
                .toList();
    }

    @Transactional
    public NotificationResponse markRead(UUID id, UUID tenantId) {
        Notification n = notificationRepository.findById(id)
                .filter(notif -> notif.getTenantId().equals(tenantId))
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        n.setReadStatus(true);
        notificationRepository.save(n);
        return new NotificationResponse(n.getId(), n.getTenantId(), n.getRecipientId(),
                n.getTitle(), n.getMessage(), n.isReadStatus(), n.getCreatedAt());
    }
}
