package com.campustrace.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.campustrace.dto.request.CreateReportRequest;
import com.campustrace.dto.request.UpdateReportStatusRequest;
import com.campustrace.dto.response.ApiResponse;
import com.campustrace.dto.response.MatchResponse;
import com.campustrace.dto.response.PagedResponse;
import com.campustrace.dto.response.ReportResponse;
import com.campustrace.enums.ItemCategory;
import com.campustrace.enums.ItemStatus;
import com.campustrace.enums.ItemType;
import com.campustrace.service.AuthService;
import com.campustrace.service.ItemReportService;
import com.campustrace.service.MatchingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reports")
public class ItemReportController {

	private final ItemReportService reportService;
	private final MatchingService matchingService;
	private final AuthService authService;

	public ItemReportController(ItemReportService reportService, MatchingService matchingService, AuthService authService) {
		this.reportService = reportService;
		this.matchingService = matchingService;
		this.authService = authService;
	}

	@PostMapping
	public ApiResponse<ReportResponse> create(@Valid @RequestBody CreateReportRequest request, Principal principal) {
		return ApiResponse.ok(reportService.create(request, authService.currentUser(principal.getName())), "Report created");
	}

	@PostMapping(value = "/multipart", consumes = "multipart/form-data")
	public ApiResponse<ReportResponse> createWithPhotos(@Valid @RequestPart("report") CreateReportRequest request,
			@RequestPart(value = "photos", required = false) List<MultipartFile> photos, Principal principal) {
		return ApiResponse.ok(reportService.create(request, photos, authService.currentUser(principal.getName())),
				"Report created");
	}

	@GetMapping
	public ApiResponse<PagedResponse<ReportResponse>> list(
			@RequestParam(required = false) ItemType type,
			@RequestParam(required = false) ItemCategory category,
			@RequestParam(required = false) ItemStatus status,
			@RequestParam(required = false) String locationName,
			@RequestParam(required = false) String keyword,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ApiResponse.ok(reportService.search(type, category, status, locationName, keyword, page, size), "Reports");
	}

	@GetMapping("/{id}")
	public ApiResponse<ReportResponse> get(@PathVariable Long id) {
		return ApiResponse.ok(reportService.get(id), "Report details");
	}

	@GetMapping("/my")
	public ApiResponse<List<ReportResponse>> my(Principal principal) {
		return ApiResponse.ok(reportService.myReports(authService.currentUser(principal.getName())), "My reports");
	}

	@GetMapping("/{reportId}/matches")
	public ApiResponse<List<MatchResponse>> matches(@PathVariable Long reportId) {
		return ApiResponse.ok(matchingService.matchesForReport(reportService.getEntity(reportId)), "Report matches");
	}

	@PatchMapping("/{id}/status")
	public ApiResponse<ReportResponse> updateStatus(@PathVariable Long id,
			@Valid @RequestBody UpdateReportStatusRequest request, Principal principal) {
		return ApiResponse.ok(reportService.updateStatus(id, request, authService.currentUser(principal.getName())),
				"Report status updated");
	}
}
