package com.example.jwtsecurity.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.jwtsecurity.dto.AuthResponse;
import com.example.jwtsecurity.dto.LoginRequest;
import com.example.jwtsecurity.dto.RefreshTokenRequest;
import com.example.jwtsecurity.dto.RegisterRequest;
import com.example.jwtsecurity.dto.UserResponse;
import com.example.jwtsecurity.service.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	// REGISTER
	@PostMapping("/register")
	public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {

		UserResponse response = authService.register(request);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// LOGIN
	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {

		AuthResponse response = authService.login(request);

		return ResponseEntity.ok(response);
	}

	// REFRESH TOKEN
	@PostMapping("/refresh")
	public ResponseEntity<String> refresh(@RequestBody RefreshTokenRequest request) {

		String response = authService.refreshToken(request.getRefreshToken());

		return ResponseEntity.ok(response);
	}

	// LOGOUT
	/*
	 * @PostMapping("/logout") public ResponseEntity<Map<String, String>> logout(
	 * 
	 * @RequestBody RefreshTokenRequest request) {
	 * 
	 * String message = authService.logout(request.getRefreshToken());
	 * 
	 * return ResponseEntity.ok( Map.of("message", message) ); }
	 */
}
