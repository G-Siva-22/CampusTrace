package com.campustrace.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.campustrace.enums.ItemCategory;
import com.campustrace.enums.ItemStatus;
import com.campustrace.enums.ItemType;

public record ReportResponse(
		Long id,
		Long userId,
		String reporterName,
		ItemType type,
		String title,
		String description,
		ItemCategory category,
		String locationName,
		LocalDateTime itemTime,
		ItemStatus status,
		Boolean heldBySecurity,
		Boolean hasPhoto,
		List<String> photoUrls,
		LocalDateTime createdAt,
		LocalDateTime expiresAt,
		Integer matchesFound) {
}
