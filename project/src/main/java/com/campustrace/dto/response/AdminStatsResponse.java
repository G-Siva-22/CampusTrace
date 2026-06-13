package com.campustrace.dto.response;

import java.util.List;

public record AdminStatsResponse(long totalReports, long openReports, long resolvedReports, double matchRate,
		List<LocationCount> topLocations) {
	public record LocationCount(String name, long count) {
	}
}
