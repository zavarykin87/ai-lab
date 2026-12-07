package com.zavarykin.spring_ai.task;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class TaskConfirmationService {

    private final ConcurrentMap<UUID, DeletionRequest> pending = new ConcurrentHashMap<>();

    private final DeveloperTaskService taskService;

    public TaskConfirmationService(DeveloperTaskService taskService) {
        this.taskService = taskService;
    }

    public DeletionRequest requestDeletion(long taskId) {
        Instant now = Instant.now();

        pending.values().removeIf(request -> !request.expiresAt().isAfter(now));

        DeveloperTask task = taskService.findById(taskId);

        var request = new DeletionRequest(
                UUID.randomUUID(),
                task.id(),
                task.title(),
                now.plus(Duration.ofMinutes(5))
        );

        pending.put(request.confirmationId(), request);

        return request;
    }

    public void confirmDeletion(UUID confirmationId) {
        DeletionRequest request = pending.remove(confirmationId);

        if (request == null) {
            throw new IllegalArgumentException("Invalid or already used confirmation");
        }

        if (!request.expiresAt().isAfter(Instant.now())) {
            throw new IllegalArgumentException( "Confirmation has expired");
        }

        taskService.deleteTask(request.taskId());
    }
}

