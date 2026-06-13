package com.campustrace.dto.request;

import com.campustrace.enums.ItemStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateReportStatusRequest(@NotNull ItemStatus status) {
}
