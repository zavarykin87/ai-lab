package com.zavarykin.spring_ai.structured;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskGenerationRequest(

        @NotBlank @Size(max = 4000) String message

) {
}
