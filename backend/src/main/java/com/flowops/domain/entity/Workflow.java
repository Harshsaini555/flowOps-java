package com.flowops.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workflows",
        indexes = @Index(name = "idx_workflows_tenant", columnList = "tenant_id"))
public class Workflow {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private UUID createdBy;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    public Workflow() {}

    private Workflow(Builder b) {
        this.id = b.id;
        this.tenantId = b.tenantId;
        this.name = b.name;
        this.description = b.description;
        this.createdBy = b.createdBy;
    }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public UUID getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }

    public static class Builder {
        private UUID id;
        private UUID tenantId;
        private String name;
        private String description;
        private UUID createdBy;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder tenantId(UUID tenantId) { this.tenantId = tenantId; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder createdBy(UUID createdBy) { this.createdBy = createdBy; return this; }
        public Workflow build() { return new Workflow(this); }
    }
}
