package com.example.jwtsecurity.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.jwtsecurity.entity.User;
import com.example.jwtsecurity.repository.UserRepository;

import lombok.Builder;
import lombok.Data;

@Service
@Data
@Builder
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository repository;

	public CustomUserDetailsService(UserRepository repository) {
		super();
		this.repository = repository;
	}

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		User user = repository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("User with email " + email + " does not exist"));

		UserDetails userDetails = org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
				.password(user.getPassword()).authorities(user.getRole().name()).disabled(!user.isEnabled())
				.accountExpired(false).accountLocked(false).credentialsExpired(false).build();
		return userDetails;
	}

}
