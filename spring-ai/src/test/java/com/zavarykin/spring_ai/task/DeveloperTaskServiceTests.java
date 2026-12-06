package com.zavarykin.spring_ai.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;

import java.util.ArrayList;
import java.util.List;

class DeveloperTaskServiceTests {

    private AnnotationConfigApplicationContext context;
    private DeveloperTaskService service;
    private StubRepository repository;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext(DeveloperTaskService.class, Config.class);
        service = context.getBean(DeveloperTaskService.class);
        repository = context.getBean(StubRepository.class);
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @ParameterizedTest
    @CsvSource({
        "TODO, TODO",
        "'  done  ', DONE",
        "in_progress, IN_PROGRESS",
        "in progress, IN_PROGRESS",
        "in-progress, IN_PROGRESS"
    })
    void normalizesStatusAndReturnsMatchingTasks(String status, String normalizedStatus) {
        var task = new DeveloperTask(1L, "Write tests", "Cover task status lookup", normalizedStatus);
        repository.tasks = List.of(task);

        assertThat(service.findByStatus(status)).containsExactly(task);

        assertThat(repository.requestedStatuses).containsExactly(normalizedStatus);
    }

    @Test
    void returnsEmptyListWhenNoTasksMatch() {
        assertThat(service.findByStatus("DONE")).isEmpty();

        assertThat(repository.requestedStatuses).containsExactly("DONE");
    }

    @Test
    void rejectsUnsupportedStatusBeforeCallingRepository() {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> service.findByStatus("blocked"))
            .withMessage("Unsupported task status: blocked");

        assertThat(repository.requestedStatuses).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void rejectsMissingOrBlankStatusBeforeCallingRepository(String status) {
        assertThatExceptionOfType(ConstraintViolationException.class)
            .isThrownBy(() -> service.findByStatus(status));

        assertThat(repository.requestedStatuses).isEmpty();
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class Config {

        @Bean
        StubRepository repository() {
            return new StubRepository();
        }

        @Bean
        static MethodValidationPostProcessor methodValidationPostProcessor() {
            return new MethodValidationPostProcessor();
        }
    }

    private static class StubRepository extends DeveloperTaskRepository {

        private final List<String> requestedStatuses = new ArrayList<>();
        private List<DeveloperTask> tasks = List.of();

        StubRepository() {
            super(null);
        }

        @Override
        public List<DeveloperTask> findByStatus(String status) {
            requestedStatuses.add(status);
            return tasks;
        }
    }
}
