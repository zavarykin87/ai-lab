package com.zavarykin.spring_ai.task;

import org.junit.jupiter.api.Test;
import org.springframework.ai.converter.BeanOutputConverter;

import com.zavarykin.spring_ai.structured.TaskDraft;

class TaskSchemaTest {

    @Test
    void shouldGenerateJsonSchema() {

        var converter =
                new BeanOutputConverter<>(TaskDraft.class);

        System.out.println(converter.getJsonSchema());
    }
}
