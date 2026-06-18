package com.flowops.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications",
        indexes = {
                @Index(name = "idx_notif_tenant", columnList = "tenant_id"),
                @Index(name = "idx_notif_recipient", columnList = "recipient_id")
        })
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false)
    private UUID recipientId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String message;

    private boolean readStatus = false;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    public Notification() {}

    private Notification(Builder b) {
        this.id = b.id;
        this.tenantId = b.tenantId;
        this.recipientId = b.recipientId;
        this.title = b.title;
        this.message = b.message;
        this.readStatus = b.readStatus;
    }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getRecipientId() { return recipientId; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public boolean isReadStatus() { return readStatus; }
    public Instant getCreatedAt() { return createdAt; }

    public void setReadStatus(boolean readStatus) { this.readStatus = readStatus; }

    public static class Builder {
        private UUID id;
        private UUID tenantId;
        private UUID recipientId;
        private String title;
        private String message;
        private boolean readStatus = false;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder tenantId(UUID tenantId) { this.tenantId = tenantId; return this; }
        public Builder recipientId(UUID recipientId) { this.recipientId = recipientId; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder message(String message) { this.message = message; return this; }
        public Builder readStatus(boolean readStatus) { this.readStatus = readStatus; return this; }
        public Notification build() { return new Notification(this); }
    }
}
