
package com.arpit.agentdev.controller;

import com.arpit.agentdev.dto.request.ArchitecturePlanRequest;
import com.arpit.agentdev.dto.response.ArchitecturePlanResponse;
import com.arpit.agentdev.service.ArchitecturePlanningService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/architecture")
public class ArchitecturePlanningController {

    private final ArchitecturePlanningService architecturePlanningService;

    // Constructor injection
    public ArchitecturePlanningController(
            ArchitecturePlanningService architecturePlanningService) {

        this.architecturePlanningService = architecturePlanningService;
    }

    // 1. Generate architecture plan from approved requirements
    @PostMapping("/generate")
    public ArchitecturePlanResponse generateArchitecturePlan(
            @Valid @RequestBody ArchitecturePlanRequest request) {

        return architecturePlanningService.generateArchitecturePlan(
                request.requirementSessionId()
        );
    }

    // 2. Retrieve a specific architecture plan
    @GetMapping("/{planId}")
    public ArchitecturePlanResponse getArchitecturePlan(
            @PathVariable UUID planId) {

        return architecturePlanningService.getArchitecturePlan(planId);
    }

    // 3. Retrieve the latest architecture plan for a requirement session
    @GetMapping("/requirement/{requirementSessionId}")
    public ArchitecturePlanResponse getLatestArchitecturePlan(
            @PathVariable UUID requirementSessionId) {

        return architecturePlanningService.getLatestArchitecturePlan(
                requirementSessionId
        );
    }

    // 4. Approve architecture plan
    @PostMapping("/{planId}/approve")
    public ArchitecturePlanResponse approveArchitecturePlan(
            @PathVariable UUID planId) {

        return architecturePlanningService.approveArchitecturePlan(planId);
    }

    // 5. Reject architecture plan
    @PostMapping("/{planId}/reject")
    public ArchitecturePlanResponse rejectArchitecturePlan(
            @PathVariable UUID planId) {

        return architecturePlanningService.rejectArchitecturePlan(planId);
    }

}
