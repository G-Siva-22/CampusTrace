package com.campustrace.dto.request;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ResolveHandoffRequest(@NotBlank String agreedLocation, @NotNull LocalDateTime agreedTime) {
}
