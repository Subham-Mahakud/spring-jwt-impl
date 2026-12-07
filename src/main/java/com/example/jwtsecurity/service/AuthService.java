package com.example.jwtsecurity.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.jwtsecurity.dto.AuthResponse;
import com.example.jwtsecurity.dto.LoginRequest;
import com.example.jwtsecurity.dto.RegisterRequest;
import com.example.jwtsecurity.dto.UserResponse;
import com.example.jwtsecurity.entity.Role;
import com.example.jwtsecurity.entity.User;
import com.example.jwtsecurity.repository.RefreshTokenRepository;
import com.example.jwtsecurity.repository.UserRepository;
import com.example.jwtsecurity.security.JwtService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {
	private final UserRepository repository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final UserDetailsService detailsService;
	
	//private final RefreshTokenRepository refreshTokenRepository;
	
	public UserResponse register(RegisterRequest request) {

	    // Check whether email already exists
	    if (repository.existsByEmail(request.getEmail())) {
	        throw new RuntimeException("Email already registered");
	    }

	    // Create new user
	    User user = new User();

	    user.setName(request.getName());
	    user.setEmail(request.getEmail());

	    // Encrypt password using BCrypt
	    user.setPassword(passwordEncoder.encode(request.getPassword()));

	    // Assign default role
	    user.setRole(Role.ROLE_USER);

	    user.setEnabled(true);

	    // Save user
	    User savedUser = repository.save(user);

	    // Prepare response
	    UserResponse response = new UserResponse();

	    response.setId(savedUser.getId());
	    response.setName(savedUser.getName());
	    response.setEmail(savedUser.getEmail());
	    response.setRole(savedUser.getRole().name());
	    response.setMessage("User registered successfully");

	    return response;
	}

	public AuthResponse login(LoginRequest request) {
		Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
		
		UserDetails principal = (UserDetails)authentication.getPrincipal();
		
		 String accessToken =
	                jwtService.generateAccessToken(principal);

	        String refreshToken =
	                jwtService.generateRefreshToken(principal);

	        return new AuthResponse(
	                accessToken,
	                refreshToken
	        );
	}

	
	/*public String logout(String refreshToken) { //for future implementation

	    // Hash the received refresh token

	    // Find refresh token in database

	    // Check whether already revoked

	    // Revoke refresh token

	    //After revoking update to DB

	    return "Logout successful";
	}*/
	
	public String refreshToken(String refreshToken) {
		String name=jwtService.extractUsername(refreshToken);
		
		UserDetails details=detailsService.loadUserByUsername(name);
		if(!jwtService.isTokenValid(refreshToken, details, "refresh") && jwtService.isTokenExpired(refreshToken)) {
			 throw new BadCredentialsException(
		                "Invalid refresh token"
		        );
		}
		return jwtService.generateAccessToken(details);
	}
}
