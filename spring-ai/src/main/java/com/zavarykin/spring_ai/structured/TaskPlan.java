package com.zavarykin.spring_ai.structured;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TaskPlan(

        @NotEmpty @Size(max = 10) List<@Valid TaskDraft> tasks

) {
}
