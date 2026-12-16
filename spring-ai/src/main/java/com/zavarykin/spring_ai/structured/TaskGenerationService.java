package com.zavarykin.spring_ai.structured;

import jakarta.validation.Validator;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskGenerationService {

    private static final String SYSTEM_PROMPT = """
            You are a senior software engineering assistant.

            Convert the user's request into a developer task.

            Rules:
            - Generate a clear and concise title.
            - Provide a meaningful technical description.
            - Use one of the allowed priorities.
            - Default priority is MEDIUM.
            - Estimate the implementation time in whole hours.
            - Estimated hours must be between 1 and 160.
            - Write all text fields in English.
            - Generate a task draft only.
            """;

    private final ChatClient chatClient;
    private final Validator validator;

    public TaskGenerationService(ChatModel chatModel, Validator validator) {
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .build();

        this.validator = validator;
    }

    public TaskDraft generateTask(String message) {

        TaskDraft draft = chatClient.prompt()
                .user(message)
                .call()
                .entity(TaskDraft.class,
                        spec -> spec
                                .useProviderStructuredOutput()
                                .validateSchema());

        validateDraft(draft);

        return draft;
    }

    public TaskPlan generatePlan(String message) {

        TaskPlan plan = chatClient.prompt()
                .system("""
                        You are a senior Java architect.
                        Break the user's feature request into
                        at most 10 implementation tasks.
                        Estimate each task in hours.
                        """)
                .user(message)
                .call()
                .entity(TaskPlan.class, spec -> spec
                        .useProviderStructuredOutput()
                        .validateSchema());

        if (plan == null || !validator.validate(plan).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "The model generated an invalid task plan");
        }

        return plan;
    }

    private void validateDraft(TaskDraft draft) {

        if (draft == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "The model returned an empty response");
        }

        var violations = validator.validate(draft);

        if (!violations.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "The model generated an invalid task draft");
        }
    }
}
