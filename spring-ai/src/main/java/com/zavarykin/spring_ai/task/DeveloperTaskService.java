package com.zavarykin.spring_ai.task;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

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

