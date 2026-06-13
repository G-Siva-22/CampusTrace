package com.campustrace.dto.response;

import java.time.LocalDateTime;

import com.campustrace.enums.HandoffStatus;

public record HandoffResponse(
		Long id,
		Long matchId,
		UserResponse claimer,
		MatchResponse match,
		String agreedLocation,
		LocalDateTime agreedTime,
		HandoffStatus status,
		LocalDateTime resolvedAt,
		LocalDateTime createdAt) {
}
