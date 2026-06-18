package com.flowops.domain.entity;

import com.flowops.domain.enums.WorkflowState;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workflow_actions",
        indexes = @Index(name = "idx_wa_instance", columnList = "workflow_instance_id"))
public class WorkflowAction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID workflowInstanceId;

    @Column(nullable = false)
    private String action;

    @Enumerated(EnumType.STRING)
    private WorkflowState fromState;

    @Enumerated(EnumType.STRING)
    private WorkflowState toState;

    @Column(nullable = false)
    private UUID performedBy;

    @Column(nullable = false)
    private Instant timestamp;

    public WorkflowAction() {}

    private WorkflowAction(Builder b) {
        this.id = b.id;
        this.workflowInstanceId = b.workflowInstanceId;
        this.action = b.action;
        this.fromState = b.fromState;
        this.toState = b.toState;
        this.performedBy = b.performedBy;
        this.timestamp = b.timestamp;
    }

    public static Builder builder() { return new Builder(); }

    public UUID getId() { return id; }
    public UUID getWorkflowInstanceId() { return workflowInstanceId; }
    public String getAction() { return action; }
    public WorkflowState getFromState() { return fromState; }
    public WorkflowState getToState() { return toState; }
    public UUID getPerformedBy() { return performedBy; }
    public Instant getTimestamp() { return timestamp; }

    public static class Builder {
        private UUID id;
        private UUID workflowInstanceId;
        private String action;
        private WorkflowState fromState;
        private WorkflowState toState;
        private UUID performedBy;
        private Instant timestamp;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder workflowInstanceId(UUID workflowInstanceId) { this.workflowInstanceId = workflowInstanceId; return this; }
        public Builder action(String action) { this.action = action; return this; }
        public Builder fromState(WorkflowState fromState) { this.fromState = fromState; return this; }
        public Builder toState(WorkflowState toState) { this.toState = toState; return this; }
        public Builder performedBy(UUID performedBy) { this.performedBy = performedBy; return this; }
        public Builder timestamp(Instant timestamp) { this.timestamp = timestamp; return this; }
        public WorkflowAction build() { return new WorkflowAction(this); }
    }
}
