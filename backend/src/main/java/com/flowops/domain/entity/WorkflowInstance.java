package com.flowops.domain.entity;

import com.flowops.domain.enums.InstanceStatus;
import com.flowops.domain.enums.WorkflowState;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workflow_instances",
        indexes = {
                @Index(name = "idx_wi_workflow", columnList = "workflow_id"),
                @Index(name = "idx_wi_initiated_by", columnList = "initiated_by")
        })
public class WorkflowInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID workflowId;

    @Column(nullable = false)
    private UUID initiatedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkflowState currentState;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InstanceStatus status;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    public WorkflowInstance() {}

    private WorkflowInstance(Builder b) {
        this.id = b.id;
        this.workflowId = b.workflowId;
        this.initiatedBy = b.initiatedBy;
        this.currentState = b.currentState;
        this.status = b.status;
    }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public UUID getWorkflowId() { return workflowId; }
    public UUID getInitiatedBy() { return initiatedBy; }
    public WorkflowState getCurrentState() { return currentState; }
    public InstanceStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

    public void setCurrentState(WorkflowState currentState) { this.currentState = currentState; }
    public void setStatus(InstanceStatus status) { this.status = status; }

    public static class Builder {
        private UUID id;
        private UUID workflowId;
        private UUID initiatedBy;
        private WorkflowState currentState;
        private InstanceStatus status;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder workflowId(UUID workflowId) { this.workflowId = workflowId; return this; }
        public Builder initiatedBy(UUID initiatedBy) { this.initiatedBy = initiatedBy; return this; }
        public Builder currentState(WorkflowState currentState) { this.currentState = currentState; return this; }
        public Builder status(InstanceStatus status) { this.status = status; return this; }
        public WorkflowInstance build() { return new WorkflowInstance(this); }
    }
}
