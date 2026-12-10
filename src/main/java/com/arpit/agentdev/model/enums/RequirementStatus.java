
package com.arpit.agentdev.model.enums;

public enum RequirementStatus {

    // Session has been created but analysis has not started
    DRAFT,

    // AgentDev is gathering and analyzing requirements
    IN_PROGRESS,

    // AgentDev needs more information from the user
    AWAITING_CLARIFICATION,

    // Requirements are prepared and waiting for user approval
    AWAITING_APPROVAL,

    // User has approved the finalized requirements
    APPROVED,

    // User has rejected the proposed requirements
    REJECTED
}
