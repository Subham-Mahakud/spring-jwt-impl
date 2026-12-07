package com.example.jwtsecurity.security;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	@Value("${jwt.secret}")
	private String secret;

	@Value("${jwt.access-expiration}")
	private long accessExpiration;

	@Value("${jwt.refresh-expiration}")
	private long refreshExpiration;

	private SecretKey getSignKey() {
		byte[] decode = Decoders.BASE64.decode(secret);

		return Keys.hmacShaKeyFor(decode);
	}

	public String generateAccessToken(UserDetails userDetails) {
		Map<String, Object> claim = new HashMap<>();
		claim.put("token_type", "access");
		claim.put("authorities", userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());

		return buildToken(claim, userDetails, accessExpiration);
	}

	public String generateRefreshToken(UserDetails userDetails) {
		Map<String, Object> claim = new HashMap<>();
		claim.put("token_type", "refresh");

		return buildToken(claim, userDetails, refreshExpiration);
	}

	public String extractUsername(String token) {
		return extractAllClaims(token).getSubject();
	}

	public Claims extractAllClaims(String token) {

		return Jwts.parser().verifyWith(getSignKey()).build().parseSignedClaims(token).getPayload();
	}

	public boolean isTokenExpired(String token) {
		Claims claims = extractAllClaims(token);

		return claims.getExpiration()==null || claims.getExpiration().before(new Date());
	}

	public boolean isTokenValid(String token, UserDetails userDetails, String expectedType) {

		try {
			var claims = extractAllClaims(token);

			return claims.getSubject().equals(userDetails.getUsername())
					&& claims.get("token_type", String.class).equals(expectedType)
					&& claims.getExpiration().after(new Date()) && userDetails.isEnabled()
					&& userDetails.isAccountNonExpired() && userDetails.isAccountNonLocked()
					&& userDetails.isCredentialsNonExpired();
		} catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
			return false;
		}

	}

	private String buildToken(Map<String, Object> claims, UserDetails userDetails, long expiration) {
		return Jwts.builder().claims(claims).subject(userDetails.getUsername()).issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + expiration)).signWith(getSignKey(), Jwts.SIG.HS256)
				.compact();
	}
}
