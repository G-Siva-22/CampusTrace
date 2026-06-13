package com.campustrace.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campustrace.dto.request.LoginRequest;
import com.campustrace.dto.request.RegisterRequest;
import com.campustrace.dto.response.ApiResponse;
import com.campustrace.dto.response.AuthResponse;
import com.campustrace.dto.response.UserResponse;
import com.campustrace.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/register")
	public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
		return ApiResponse.ok(authService.register(request), "Registered successfully");
	}

	@PostMapping("/login")
	public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
		return ApiResponse.ok(authService.login(request), "Logged in successfully");
	}

	@GetMapping("/me")
	public ApiResponse<UserResponse> me(Principal principal) {
		return ApiResponse.ok(authService.toUserResponse(authService.currentUser(principal.getName())), "Current user");
	}
}
