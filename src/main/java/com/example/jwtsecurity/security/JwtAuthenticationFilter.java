package com.example.jwtsecurity.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.jwtsecurity.dto.CustomUserPrincipal;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final UserDetailsService userDetailsService;

	private final JwtService jwtService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String authHeader = request.getHeader("Authorization");
		String path = request.getServletPath();
		if (path.equals("/api/auth/register")
	            || path.equals("/api/auth/login")
	            || path.equals("/api/auth/refresh")) {

	        filterChain.doFilter(request, response);
	        return;
	    }
		
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		String jwtToken = authHeader.substring(7);

		try {
			String username = jwtService.extractUsername(jwtToken);

			if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
				UserDetails userDetails = userDetailsService.loadUserByUsername(username);

				if (!jwtService.isTokenValid(jwtToken, userDetails, "access")) {
					response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired access token");
					return;
				}

				UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
						new CustomUserPrincipal(userDetails.getUsername(), userDetails.getAuthorities()), null,
						userDetails.getAuthorities());

				authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

				SecurityContextHolder.getContext().setAuthentication(authentication);
			}

		} catch (JwtException | IllegalArgumentException e) {
			SecurityContextHolder.clearContext();

			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired JWT");
			return;
		}

		filterChain.doFilter(request, response);
	}

}
