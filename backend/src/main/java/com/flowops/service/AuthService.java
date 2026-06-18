package com.flowops.service;

import com.flowops.domain.entity.RefreshToken;
import com.flowops.domain.entity.User;
import com.flowops.domain.repository.RefreshTokenRepository;
import com.flowops.domain.repository.UserRepository;
import com.flowops.dto.request.AuthRequests.LoginRequest;
import com.flowops.dto.request.AuthRequests.RefreshRequest;
import com.flowops.dto.request.AuthRequests.RegisterRequest;
import com.flowops.dto.response.Responses.AuthResponse;
import com.flowops.exception.ConflictException;
import com.flowops.exception.ResourceNotFoundException;
import com.flowops.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;

    @Value("${app.refresh-token.expiry-ms}")
    private long refreshExpiryMs;

    public AuthService(UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authManager) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authManager = authManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmailAndTenantId(req.email(), req.tenantId())) {
            throw new ConflictException("Email already registered in this tenant");
        }
        User user = userRepository.save(User.builder()
                .tenantId(req.tenantId())
                .firstName(req.firstName())
                .lastName(req.lastName())
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .role(req.role())
                .build());
        return buildTokenPair(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return buildTokenPair(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest req) {
        RefreshToken rt = refreshTokenRepository.findByToken(req.refreshToken())
                .orElseThrow(() -> new ResourceNotFoundException("Refresh token not found"));
        if (rt.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(rt);
            throw new ResourceNotFoundException("Refresh token expired");
        }
        User user = userRepository.findById(rt.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return buildTokenPair(user);
    }

    private AuthResponse buildTokenPair(User user) {
        String access = jwtService.generate(user.getEmail(), Map.of(
                "tenantId", user.getTenantId().toString(),
                "role", user.getRole().name(),
                "userId", user.getId().toString()
        ));
        refreshTokenRepository.deleteByUserId(user.getId());
        RefreshToken rt = refreshTokenRepository.save(RefreshToken.builder()
                .userId(user.getId())
                .token(UUID.randomUUID().toString())
                .expiresAt(Instant.now().plusMillis(refreshExpiryMs))
                .build());
        return new AuthResponse(access, rt.getToken());
    }
}
