package com.zavarykin.spring_ai.embedding;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@Tag("integration")
@SpringBootTest
public class EmbeddindServiceTest {

    @Autowired
    private EmbeddingService embeddingService;

    @Test
    void embedTest() {

        float[] result = embeddingService.embed("hello world");
        assertNotNull(result);
    }



}
