package com.campustrace.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campustrace.dto.request.ClaimMatchRequest;
import com.campustrace.dto.request.UpdateMatchStatusRequest;
import com.campustrace.dto.response.ApiResponse;
import com.campustrace.dto.response.HandoffResponse;
import com.campustrace.dto.response.MatchResponse;
import com.campustrace.service.AuthService;
import com.campustrace.service.HandoffService;
import com.campustrace.service.MatchingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

	private final MatchingService matchingService;
	private final HandoffService handoffService;
	private final AuthService authService;

	public MatchController(MatchingService matchingService, HandoffService handoffService, AuthService authService) {
		this.matchingService = matchingService;
		this.handoffService = handoffService;
		this.authService = authService;
	}

	@GetMapping
	public ApiResponse<List<MatchResponse>> myMatches(Principal principal) {
		return ApiResponse.ok(matchingService.matchesForUser(authService.currentUser(principal.getName()).getId()),
				"My matches");
	}

	@PostMapping("/{matchId}/claim")
	public ApiResponse<HandoffResponse> claim(@PathVariable Long matchId, @RequestBody(required = false) ClaimMatchRequest request,
			Principal principal) {
		return ApiResponse.ok(handoffService.claim(matchId, authService.currentUser(principal.getName())), "Match claimed");
	}

	@PatchMapping("/{matchId}")
	public ApiResponse<MatchResponse> update(@PathVariable Long matchId, @Valid @RequestBody UpdateMatchStatusRequest request) {
		return ApiResponse.ok(matchingService.toResponse(matchingService.updateStatus(matchId, request.status()), null),
				"Match updated");
	}
}
