package ru.softtrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BehaviorSetCreateRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 255)
        String name,
        List<Integer> behaviorIds
) {
}
