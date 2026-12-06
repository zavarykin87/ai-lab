package com.zavarykin.spring_ai.task;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.JdbcClientAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.JdbcTemplateAutoConfiguration;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.IntStream;

@Tag("integration")
@SpringJUnitConfig(DeveloperTaskRepositoryIntegrationTests.Config.class)
@ContextConfiguration(initializers = ConfigDataApplicationContextInitializer.class)
@Transactional
class DeveloperTaskRepositoryIntegrationTests {

    @Autowired
    private DeveloperTaskRepository repository;

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void createsTaskWithGeneratedIdAndTodoStatus() {
        var task = repository.create("Review O'Brien's change", "Check the task query");

        assertThat(task.id()).isPositive();
        assertThat(task).isEqualTo(new DeveloperTask(
            task.id(), "Review O'Brien's change", "Check the task query", "TODO"));
        assertThat(repository.findById(task.id())).contains(task);
    }

    @Test
    void updatesStatusAndReturnsThePersistedTask() {
        var task = repository.create("Review migration", "Check the database schema");
        var expected = new DeveloperTask(task.id(), task.title(), task.description(), "IN_PROGRESS");

        assertThat(repository.updateStatus(task.id(), "IN_PROGRESS")).contains(expected);
        assertThat(repository.findById(task.id())).contains(expected);
    }

    @Test
    void findsOnlyMatchingTasksInIdOrderWithALimitOfTwenty() {
        var expectedTasks = new ArrayList<>(jdbcClient.sql("""
                SELECT id, title, description, status
                FROM lab_tasks.developer_tasks
                WHERE status = 'DONE'
                """).query(DeveloperTask.class).list());

        IntStream.rangeClosed(1, 21).forEach(number -> {
            var task = repository.create("Task " + number, "Status lookup fixture");
            jdbcClient.sql("UPDATE lab_tasks.developer_tasks SET status = 'DONE' WHERE id = :id")
                .param("id", task.id())
                .update();
            expectedTasks.add(new DeveloperTask(task.id(), task.title(), task.description(), "DONE"));
            repository.create("Unrelated task " + number, "Remains TODO");
        });
        expectedTasks.sort(Comparator.comparingLong(DeveloperTask::id));

        assertThat(repository.findByStatus("DONE")).containsExactlyElementsOf(expectedTasks.subList(0, 20));
    }

    @Test
    void findsNoTasksForAnUnmatchedStatus() {
        assertThat(repository.findByStatus("UNKNOWN")).isEmpty();
    }

    @Test
    void deletesExistingTaskAndReturnsFalseOnRepeat() {
        var task = repository.create("Remove obsolete task", "Verify deletion");

        assertThat(repository.deleteById(task.id())).isTrue();
        assertThat(repository.findById(task.id())).isEmpty();
        assertThat(repository.deleteById(task.id())).isFalse();
    }

    @Test
    void returnsEmptyWhenUpdatingAnAbsentTask() {
        assertThat(repository.updateStatus(0L, "DONE")).isEmpty();
    }

    @TestConfiguration(proxyBeanMethods = false)
    @Import(DeveloperTaskRepository.class)
    @ImportAutoConfiguration({
        DataSourceAutoConfiguration.class,
        DataSourceTransactionManagerAutoConfiguration.class,
        JdbcTemplateAutoConfiguration.class,
        JdbcClientAutoConfiguration.class,
        FlywayAutoConfiguration.class
    })
    static class Config {
    }
}
