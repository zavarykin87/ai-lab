package com.zavarykin.spring_ai.chat;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
    @NotBlank String conversationId,
    @NotBlank String message) {
}
