package com.campustrace.dto.response;

public record ProfileResponse(Long id, String name, String email, Integer karmaPoints, long resolvedCount,
		long openReportsCount, long reportsCreated) {
}
