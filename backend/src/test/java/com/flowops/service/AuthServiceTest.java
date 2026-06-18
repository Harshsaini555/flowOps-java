package com.flowops.service;

import com.flowops.domain.entity.User;
import com.flowops.domain.enums.Role;
import com.flowops.domain.repository.RefreshTokenRepository;
import com.flowops.domain.repository.UserRepository;
import com.flowops.dto.request.AuthRequests.LoginRequest;
import com.flowops.dto.request.AuthRequests.RegisterRequest;
import com.flowops.dto.response.Responses.AuthResponse;
import com.flowops.exception.ConflictException;
import com.flowops.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock RefreshTokenRepository refreshTokenRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock AuthenticationManager authManager;

    @InjectMocks AuthService authService;

    private final UUID tenantId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "refreshExpiryMs", 604800000L);
    }

    @Test
    void register_shouldCreateUserAndReturnTokens() {
        RegisterRequest req = new RegisterRequest(tenantId, "John", "Doe", "john@example.com", "password123", Role.EMPLOYEE);
        User savedUser = User.builder().id(UUID.randomUUID()).tenantId(tenantId)
                .email("john@example.com").role(Role.EMPLOYEE).build();

        when(userRepository.existsByEmailAndTenantId(anyString(), any())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.save(any())).thenReturn(savedUser);
        when(jwtService.generate(anyString(), any())).thenReturn("access-token");
        when(refreshTokenRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        AuthResponse response = authService.register(req);

        assertThat(response.accessToken()).isEqualTo("access-token");
        verify(userRepository).save(any());
    }

    @Test
    void register_shouldThrowConflict_whenEmailAlreadyExists() {
        RegisterRequest req = new RegisterRequest(tenantId, "John", "Doe", "john@example.com", "password123", Role.EMPLOYEE);
        when(userRepository.existsByEmailAndTenantId(anyString(), any())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void login_shouldReturnTokens_whenCredentialsValid() {
        LoginRequest req = new LoginRequest("john@example.com", "password123");
        User user = User.builder().id(UUID.randomUUID()).tenantId(tenantId)
                .email("john@example.com").role(Role.EMPLOYEE).build();

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generate(anyString(), any())).thenReturn("access-token");
        when(refreshTokenRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        AuthResponse response = authService.login(req);

        assertThat(response.accessToken()).isEqualTo("access-token");
    }
}
