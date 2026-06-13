package com.campustrace.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campustrace.dto.response.ApiResponse;
import com.campustrace.dto.response.ProfileResponse;
import com.campustrace.service.AuthService;
import com.campustrace.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;
	private final AuthService authService;

	public UserController(UserService userService, AuthService authService) {
		this.userService = userService;
		this.authService = authService;
	}

	@GetMapping("/{id}/profile")
	public ApiResponse<ProfileResponse> profile(@PathVariable Long id, Principal principal) {
		return ApiResponse.ok(userService.profile(id, authService.currentUser(principal.getName())), "User profile");
	}
}
