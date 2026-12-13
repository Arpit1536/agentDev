
package com.arpit.agentdev.controller;

import com.arpit.agentdev.dto.request.TaskDecompositionRequest;
import com.arpit.agentdev.dto.response.TaskDecompositionPlanResponse;
import com.arpit.agentdev.service.TaskDecompositionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/task-decomposition")
public class TaskDecompositionController {

    private final TaskDecompositionService taskDecompositionService;

    public TaskDecompositionController(
            TaskDecompositionService taskDecompositionService
    ) {
        this.taskDecompositionService = taskDecompositionService;
    }

    // ---------------------------------------------------------
    // 1. GENERATE TASK DECOMPOSITION
    // ---------------------------------------------------------

    @PostMapping("/generate")
    public ResponseEntity<TaskDecompositionPlanResponse> generatePlan(
            @Valid @RequestBody TaskDecompositionRequest request
    ) {

        TaskDecompositionPlanResponse response =
                taskDecompositionService.generateTaskDecomposition(
                        request.architecturePlanId()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ---------------------------------------------------------
    // 2. GET PLAN BY ID
    // ---------------------------------------------------------

    @GetMapping("/{planId}")
    public ResponseEntity<TaskDecompositionPlanResponse> getPlan(
            @PathVariable UUID planId
    ) {

        TaskDecompositionPlanResponse response =
                taskDecompositionService.getPlan(planId);

        return ResponseEntity.ok(response);
    }

    // ---------------------------------------------------------
    // 3. GET LATEST PLAN BY ARCHITECTURE PLAN ID
    // ---------------------------------------------------------

    @GetMapping("/architecture/{architecturePlanId}")
    public ResponseEntity<TaskDecompositionPlanResponse> getPlanByArchitecture(
            @PathVariable UUID architecturePlanId
    ) {

        TaskDecompositionPlanResponse response =
                taskDecompositionService.getLatestPlanByArchitecture(
                        architecturePlanId
                );

        return ResponseEntity.ok(response);
    }

    // ---------------------------------------------------------
    // 4. APPROVE PLAN
    // ---------------------------------------------------------

    @PostMapping("/{planId}/approve")
    public ResponseEntity<TaskDecompositionPlanResponse> approvePlan(
            @PathVariable UUID planId
    ) {

        TaskDecompositionPlanResponse response =
                taskDecompositionService.approvePlan(planId);

        return ResponseEntity.ok(response);
    }

    // ---------------------------------------------------------
    // 5. REJECT PLAN
    // ---------------------------------------------------------

    @PostMapping("/{planId}/reject")
    public ResponseEntity<TaskDecompositionPlanResponse> rejectPlan(
            @PathVariable UUID planId
    ) {

        TaskDecompositionPlanResponse response =
                taskDecompositionService.rejectPlan(planId);

        return ResponseEntity.ok(response);
    }
}
