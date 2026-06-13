package com.campustrace.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.campustrace.dto.request.LoginRequest;
import com.campustrace.dto.request.RegisterRequest;
import com.campustrace.dto.response.AuthResponse;
import com.campustrace.dto.response.UserResponse;
import com.campustrace.entity.User;
import com.campustrace.enums.UserRole;
import com.campustrace.exception.BadRequestException;
import com.campustrace.exception.ResourceNotFoundException;
import com.campustrace.repository.UserRepository;
import com.campustrace.security.JwtTokenProvider;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtTokenProvider jwtTokenProvider;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtTokenProvider = jwtTokenProvider;
	}

	public AuthResponse register(RegisterRequest request) {
		String email = request.email().trim().toLowerCase();
		if (!email.contains("@") || !email.endsWith("@college.edu")) {
			throw new BadRequestException("Email must be a college email ending in @college.edu");
		}
		if (userRepository.existsByEmail(email)) {
			throw new BadRequestException("Email is already registered");
		}
		User user = new User();
		user.setName(request.name());
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(request.password()));
		user.setRole(UserRole.STUDENT);
		user = userRepository.save(user);
		return new AuthResponse(jwtTokenProvider.generateToken(user), toUserResponse(user));
	}

	public AuthResponse login(LoginRequest request) {
		String email = request.email().trim().toLowerCase();
		authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		return new AuthResponse(jwtTokenProvider.generateToken(user), toUserResponse(user));
	}

	public User currentUser(String email) {
		return userRepository.findByEmail(email.trim().toLowerCase())
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	public UserResponse toUserResponse(User user) {
		return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getKarmaPoints());
	}
}
