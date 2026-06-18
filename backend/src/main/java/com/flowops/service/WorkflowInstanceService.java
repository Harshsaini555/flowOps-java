package com.flowops.service;

import com.flowops.domain.entity.WorkflowAction;
import com.flowops.domain.entity.WorkflowInstance;
import com.flowops.domain.enums.InstanceStatus;
import com.flowops.domain.enums.WorkflowEvent;
import com.flowops.domain.enums.WorkflowState;
import com.flowops.domain.repository.WorkflowActionRepository;
import com.flowops.domain.repository.WorkflowInstanceRepository;
import com.flowops.domain.repository.WorkflowRepository;
import com.flowops.dto.request.WorkflowRequests.StartInstanceRequest;
import com.flowops.dto.response.Responses.WorkflowInstanceResponse;
import com.flowops.exception.InvalidTransitionException;
import com.flowops.exception.ResourceNotFoundException;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.StateMachineEventResult;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.support.DefaultStateMachineContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class WorkflowInstanceService {

    private final WorkflowInstanceRepository instanceRepository;
    private final WorkflowActionRepository actionRepository;
    private final WorkflowRepository workflowRepository;
    private final StateMachineFactory<WorkflowState, WorkflowEvent> stateMachineFactory;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public WorkflowInstanceService(WorkflowInstanceRepository instanceRepository,
                                   WorkflowActionRepository actionRepository,
                                   WorkflowRepository workflowRepository,
                                   StateMachineFactory<WorkflowState, WorkflowEvent> stateMachineFactory,
                                   AuditService auditService,
                                   NotificationService notificationService) {
        this.instanceRepository = instanceRepository;
        this.actionRepository = actionRepository;
        this.workflowRepository = workflowRepository;
        this.stateMachineFactory = stateMachineFactory;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    @Transactional
    public WorkflowInstanceResponse start(StartInstanceRequest req, UUID tenantId, UUID userId) {
        workflowRepository.findByIdAndTenantId(req.workflowId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found"));

        WorkflowInstance instance = instanceRepository.save(WorkflowInstance.builder()
                .workflowId(req.workflowId())
                .initiatedBy(userId)
                .currentState(WorkflowState.DRAFT)
                .status(InstanceStatus.ACTIVE)
                .build());

        auditService.record(tenantId, "WorkflowInstance", instance.getId(), "CREATED", userId.toString());
        return sendEvent(instance, WorkflowEvent.SUBMIT, tenantId, userId);
    }

    @Transactional
    public WorkflowInstanceResponse approve(UUID instanceId, UUID tenantId, UUID userId) {
        WorkflowInstance instance = getInTenant(instanceId, tenantId);
        WorkflowEvent event = instance.getCurrentState() == WorkflowState.PENDING
                ? WorkflowEvent.MANAGER_APPROVE : WorkflowEvent.HR_APPROVE;
        return sendEvent(instance, event, tenantId, userId);
    }

    @Transactional
    public WorkflowInstanceResponse reject(UUID instanceId, UUID tenantId, UUID userId) {
        return sendEvent(getInTenant(instanceId, tenantId), WorkflowEvent.REJECT, tenantId, userId);
    }

    @Transactional
    public WorkflowInstanceResponse complete(UUID instanceId, UUID tenantId, UUID userId) {
        return sendEvent(getInTenant(instanceId, tenantId), WorkflowEvent.COMPLETE, tenantId, userId);
    }

    public List<WorkflowInstanceResponse> listByTenant(UUID tenantId) {
        return instanceRepository.findAllByTenantId(tenantId).stream()
                .map(this::toResponse)
                .toList();
    }

    private WorkflowInstanceResponse sendEvent(WorkflowInstance instance, WorkflowEvent event,
                                                UUID tenantId, UUID userId) {
        StateMachine<WorkflowState, WorkflowEvent> sm =
                stateMachineFactory.getStateMachine(instance.getId().toString());
        sm.startReactively().block();

        sm.getStateMachineAccessor().doWithAllRegions(a ->
                a.resetStateMachineReactively(
                        new DefaultStateMachineContext<>(instance.getCurrentState(), null, null, null)
                ).block()
        );

        WorkflowState fromState = instance.getCurrentState();

        var msg = reactor.core.publisher.Mono.just(MessageBuilder.withPayload(event).build());
        StateMachineEventResult<WorkflowState, WorkflowEvent> result =
                sm.sendEvent(msg).blockFirst();

        boolean accepted = result != null &&
                result.getResultType() == StateMachineEventResult.ResultType.ACCEPTED;

        if (!accepted) {
            sm.stopReactively().block();
            throw new InvalidTransitionException(
                    String.format("Event %s is not valid from state %s", event, fromState));
        }

        WorkflowState toState = sm.getState().getId();
        instance.setCurrentState(toState);
        if (toState == WorkflowState.COMPLETED) instance.setStatus(InstanceStatus.COMPLETED);
        if (toState == WorkflowState.REJECTED) instance.setStatus(InstanceStatus.REJECTED);
        instanceRepository.save(instance);

        actionRepository.save(WorkflowAction.builder()
                .workflowInstanceId(instance.getId())
                .action(event.name())
                .fromState(fromState)
                .toState(toState)
                .performedBy(userId)
                .timestamp(Instant.now())
                .build());

        auditService.record(tenantId, "WorkflowInstance", instance.getId(), event.name(), userId.toString());
        notificationService.create(tenantId, instance.getInitiatedBy(),
                "Workflow Update", "Your workflow moved to " + toState.name());

        sm.stopReactively().block();
        return toResponse(instance);
    }

    private WorkflowInstance getInTenant(UUID id, UUID tenantId) {
        return instanceRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstance not found"));
    }

    private WorkflowInstanceResponse toResponse(WorkflowInstance i) {
        return new WorkflowInstanceResponse(i.getId(), i.getWorkflowId(), i.getInitiatedBy(),
                i.getCurrentState(), i.getStatus(), i.getCreatedAt());
    }
}
