package com.campustrace.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.campustrace.enums.MatchStatus;

public record MatchResponse(
		Long id,
		BigDecimal score,
		String confidence,
		ScoreBreakdown scoreBreakdown,
		MatchStatus status,
		ReportResponse lostReport,
		ReportResponse foundReport,
		ReportResponse opposingReport,
		LocalDateTime createdAt) {
}
