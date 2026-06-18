package com.flowops.service;

import com.flowops.domain.entity.Notification;
import com.flowops.domain.repository.NotificationRepository;
import com.flowops.dto.response.Responses.NotificationResponse;
import com.flowops.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock NotificationRepository notificationRepository;
    @InjectMocks NotificationService notificationService;

    private final UUID tenantId = UUID.randomUUID();
    private final UUID recipientId = UUID.randomUUID();

    @Test
    void create_shouldSaveNotification() {
        notificationService.create(tenantId, recipientId, "Test", "Test message");
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void list_shouldReturnNotificationsForRecipient() {
        Notification n = Notification.builder().id(UUID.randomUUID()).tenantId(tenantId)
                .recipientId(recipientId).title("T").message("M").build();
        when(notificationRepository.findAllByTenantIdAndRecipientIdOrderByCreatedAtDesc(tenantId, recipientId))
                .thenReturn(List.of(n));

        List<NotificationResponse> result = notificationService.list(tenantId, recipientId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).title()).isEqualTo("T");
    }

    @Test
    void markRead_shouldThrowNotFound_whenNotificationDoesNotBelongToTenant() {
        UUID otherId = UUID.randomUUID();
        Notification n = Notification.builder().id(UUID.randomUUID()).tenantId(otherId)
                .recipientId(recipientId).title("T").message("M").build();
        when(notificationRepository.findById(any())).thenReturn(Optional.of(n));

        assertThatThrownBy(() -> notificationService.markRead(UUID.randomUUID(), tenantId))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
