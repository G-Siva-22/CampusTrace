package com.campustrace.dto.request;

import com.campustrace.enums.MatchStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateMatchStatusRequest(@NotNull MatchStatus status) {
}
