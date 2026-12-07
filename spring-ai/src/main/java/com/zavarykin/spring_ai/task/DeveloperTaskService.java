package com.zavarykin.spring_ai.task;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Validated
public class DeveloperTaskService {

    private static final Set<String> ALLOWED_STATUSES = Set.of("TODO", "IN_PROGRESS", "DONE");

    private final DeveloperTaskRepository repository;

    public DeveloperTaskService(DeveloperTaskRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<DeveloperTask> findByStatus(@NotBlank String status) {
        return repository.findByStatus(normalizeStatus(status));
    }

    @Transactional(readOnly = true)
    public DeveloperTask findById(@Min(1) long id) {
        return repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Task with id " + id + " not found"));   
    }

    @Transactional
    public DeveloperTask updateStatus(long id, String state) {
        validateId(id);
        return repository.updateStatus(id, normalizeStatus(state))
            .orElseThrow(() -> new IllegalArgumentException("Task with id " + id + " not found"));
    }

    @Transactional
    public DeveloperTask createTask(String title, String description) {
        if (title == null || title.isBlank() || title.length() > 200) {
            throw new IllegalArgumentException("Title must contain 1-200 characters");
        }

        if (description == null || description.isBlank() || description.length() > 2000) {
            throw new IllegalArgumentException("Description must contain 1-2000 characters");
        }

        return repository.create(title, description);
    }

    @Transactional
    public void deleteTask(long id) {
        validateId(id);
        if (!repository.deleteById(id)) {
            throw new IllegalArgumentException("Task not found: " + id);
        }
    }

    private void validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Task ID must be positive");
        }
    }

    private String normalizeStatus(String status) {
        String normalized = status.trim()
                .toUpperCase(Locale.ROOT)
                .replace(' ', '_')
                .replace('-', '_');

        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException(
                    "Unsupported task status: " + status
            );
        }
        return normalized;
    }

   
}

