package com.zavarykin.spring_ai.structured;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskGenerationController {

    private final TaskGenerationService generationService;

    public TaskGenerationController(TaskGenerationService generationService) {
        this.generationService = generationService;
    }

    @PostMapping("/generate")
    public TaskDraft generateTask(@Valid @RequestBody TaskGenerationRequest request) {
        return generationService.generateTask(request.message());
    }

    @PostMapping("/plan")
    public TaskPlan generatePlan(@Valid @RequestBody TaskGenerationRequest request) {
        return generationService.generatePlan(request.message());
    }
}
