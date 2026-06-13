package com.campustrace.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campustrace.dto.request.ResolveHandoffRequest;
import com.campustrace.dto.response.ApiResponse;
import com.campustrace.dto.response.HandoffResponse;
import com.campustrace.service.HandoffService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/handoffs")
public class HandoffController {

	private final HandoffService handoffService;

	public HandoffController(HandoffService handoffService) {
		this.handoffService = handoffService;
	}

	@GetMapping("/{id}")
	public ApiResponse<HandoffResponse> get(@PathVariable Long id) {
		return ApiResponse.ok(handoffService.get(id), "Handoff details");
	}

	@PatchMapping("/{id}/resolve")
	public ApiResponse<HandoffResponse> resolve(@PathVariable Long id, @Valid @RequestBody ResolveHandoffRequest request) {
		return ApiResponse.ok(handoffService.resolve(id, request), "Handoff resolved");
	}
}
