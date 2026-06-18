package com.flowops.domain.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_logs",
        indexes = {
                @Index(name = "idx_audit_tenant", columnList = "tenant_id"),
                @Index(name = "idx_audit_entity", columnList = "entity_type, entity_id")
        })
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false)
    private String entityType;

    @Column(nullable = false)
    private UUID entityId;

    @Column(nullable = false)
    private String action;

    @Column(nullable = false)
    private String actor;

    @Column(nullable = false)
    private Instant timestamp;

    public AuditLog() {}

    private AuditLog(Builder b) {
        this.id = b.id;
        this.tenantId = b.tenantId;
        this.entityType = b.entityType;
        this.entityId = b.entityId;
        this.action = b.action;
        this.actor = b.actor;
        this.timestamp = b.timestamp;
    }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public String getEntityType() { return entityType; }
    public UUID getEntityId() { return entityId; }
    public String getAction() { return action; }
    public String getActor() { return actor; }
    public Instant getTimestamp() { return timestamp; }

    public static class Builder {
        private UUID id;
        private UUID tenantId;
        private String entityType;
        private UUID entityId;
        private String action;
        private String actor;
        private Instant timestamp;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder tenantId(UUID tenantId) { this.tenantId = tenantId; return this; }
        public Builder entityType(String entityType) { this.entityType = entityType; return this; }
        public Builder entityId(UUID entityId) { this.entityId = entityId; return this; }
        public Builder action(String action) { this.action = action; return this; }
        public Builder actor(String actor) { this.actor = actor; return this; }
        public Builder timestamp(Instant timestamp) { this.timestamp = timestamp; return this; }
        public AuditLog build() { return new AuditLog(this); }
    }
}
