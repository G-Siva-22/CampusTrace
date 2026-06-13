package com.campustrace.dto.request;

import java.time.LocalDateTime;

import com.campustrace.enums.ItemCategory;
import com.campustrace.enums.ItemType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateReportRequest(
		@NotNull ItemType type,
		@NotBlank String title,
		@NotBlank String description,
		@NotNull ItemCategory category,
		@NotBlank String locationName,
		@NotNull LocalDateTime itemTime,
		Boolean heldBySecurity) {
}
