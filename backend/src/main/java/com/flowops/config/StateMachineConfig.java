package com.flowops.config;

import com.flowops.domain.enums.WorkflowEvent;
import com.flowops.domain.enums.WorkflowState;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;

import java.util.EnumSet;

@Configuration
@EnableStateMachineFactory
public class StateMachineConfig extends StateMachineConfigurerAdapter<WorkflowState, WorkflowEvent> {

    @Override
    public void configure(StateMachineStateConfigurer<WorkflowState, WorkflowEvent> states) throws Exception {
        states.withStates()
                .initial(WorkflowState.DRAFT)
                .states(EnumSet.allOf(WorkflowState.class))
                .end(WorkflowState.COMPLETED)
                .end(WorkflowState.REJECTED);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<WorkflowState, WorkflowEvent> transitions) throws Exception {
        transitions
                .withExternal().source(WorkflowState.DRAFT).target(WorkflowState.PENDING).event(WorkflowEvent.SUBMIT).and()
                .withExternal().source(WorkflowState.PENDING).target(WorkflowState.MANAGER_APPROVED).event(WorkflowEvent.MANAGER_APPROVE).and()
                .withExternal().source(WorkflowState.MANAGER_APPROVED).target(WorkflowState.HR_APPROVED).event(WorkflowEvent.HR_APPROVE).and()
                .withExternal().source(WorkflowState.HR_APPROVED).target(WorkflowState.COMPLETED).event(WorkflowEvent.COMPLETE).and()
                .withExternal().source(WorkflowState.PENDING).target(WorkflowState.REJECTED).event(WorkflowEvent.REJECT).and()
                .withExternal().source(WorkflowState.MANAGER_APPROVED).target(WorkflowState.REJECTED).event(WorkflowEvent.REJECT);
    }
}
