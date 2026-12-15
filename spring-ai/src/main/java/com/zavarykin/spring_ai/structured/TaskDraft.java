package com.zavarykin.spring_ai.structured;

import jakarta.validation.constraints.*;

public record TaskDraft(

        @NotBlank @Size(max = 200) String title,

        @NotBlank @Size(max = 2000) String description,

        @NotNull TaskPriority priority,

        @NotNull @Min(1) @Max(160) Integer estimatedHours

) {
}
