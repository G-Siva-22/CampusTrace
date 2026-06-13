package com.campustrace.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.campustrace.dto.request.UpdateReportStatusRequest;
import com.campustrace.dto.response.AdminStatsResponse;
import com.campustrace.dto.response.ApiResponse;
import com.campustrace.dto.response.PagedResponse;
import com.campustrace.dto.response.ReportResponse;
import com.campustrace.enums.ItemStatus;
import com.campustrace.service.ItemReportService;
import com.campustrace.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

	private final ItemReportService reportService;
	private final UserService userService;

	public AdminController(ItemReportService reportService, UserService userService) {
		this.reportService = reportService;
		this.userService = userService;
	}

	@GetMapping("/reports")
	public ApiResponse<PagedResponse<ReportResponse>> reports(@RequestParam(required = false) ItemStatus status,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		return ApiResponse.ok(reportService.adminReports(status, page, size), "Admin reports");
	}

	@PatchMapping("/reports/{id}/status")
	public ApiResponse<ReportResponse> updateReport(@PathVariable Long id,
			@Valid @RequestBody UpdateReportStatusRequest request) {
		return ApiResponse.ok(reportService.adminUpdateStatus(id, request), "Admin report status updated");
	}

	@GetMapping("/stats")
	public ApiResponse<AdminStatsResponse> stats() {
		return ApiResponse.ok(userService.adminStats(), "Admin stats");
	}
}
