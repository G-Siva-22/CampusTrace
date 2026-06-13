package com.campustrace.dto.response;

import java.math.BigDecimal;

public record ScoreBreakdown(BigDecimal categoryScore, BigDecimal descriptionScore, BigDecimal locationScore,
		BigDecimal timeScore) {
}
