package com.zavarykin.spring_ai.task;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/tasks/confirmations")
public class TaskConfirmationController {

    private final TaskConfirmationService confirmationService;

    public TaskConfirmationController(TaskConfirmationService confirmationService) {
        this.confirmationService = confirmationService;
    }

    @PostMapping("/{confirmationId}/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmDeletion(@PathVariable UUID confirmationId) {
        try {
            confirmationService.confirmDeletion(confirmationId);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }
}

