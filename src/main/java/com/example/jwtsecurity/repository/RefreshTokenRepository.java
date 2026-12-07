package com.example.jwtsecurity.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.jwtsecurity.entity.RefreshToken;
import com.example.jwtsecurity.entity.User;


//future improvement to provide login and generating only one access token per refresh token
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

	Optional<RefreshToken> findByTokenHash(String tokenHash);

	long deleteByUser(User user);
}
