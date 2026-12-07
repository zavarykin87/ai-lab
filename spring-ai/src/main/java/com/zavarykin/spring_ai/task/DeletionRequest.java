package com.zavarykin.spring_ai.task;

import java.time.Instant;
import java.util.UUID;

public record DeletionRequest(
    UUID confirmationId,
    long taskId,
    String taskTitle,
    Instant expiresAt
) {}
