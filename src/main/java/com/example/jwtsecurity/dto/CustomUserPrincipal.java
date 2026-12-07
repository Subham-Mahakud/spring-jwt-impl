package com.example.jwtsecurity.dto;

import java.security.Principal;
import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;

public record CustomUserPrincipal(String username, Collection<? extends GrantedAuthority> authorities)
		implements Principal {

	@Override
	public String getName() {
		return username;
	}

}
