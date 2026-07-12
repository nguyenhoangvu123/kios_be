package com.cona.pos.service.impl;

import com.cona.pos.dto.request.LoginRequest;
import com.cona.pos.dto.response.LoginResponse;
import com.cona.pos.dto.response.UserSummaryResponse;
import com.cona.pos.entity.User;
import com.cona.pos.exception.BadRequestException;
import com.cona.pos.exception.InvalidCredentialsException;
import com.cona.pos.exception.NotFoundException;
import com.cona.pos.mapper.UserMapper;
import com.cona.pos.repository.UserRepository;
import com.cona.pos.security.JwtService;
import com.cona.pos.security.SecurityUser;
import com.cona.pos.security.TokenBlacklistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private TokenBlacklistService tokenBlacklistService;
    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AuthServiceImpl authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(UUID.randomUUID())
                .username("admin")
                .passwordHash("hashed")
                .name("Quản lý")
                .role("admin")
                .build();
    }

    @Test
    void login_success_returnsTokenAndUser() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "hashed")).thenReturn(true);
        when(jwtService.generateToken(any(SecurityUser.class))).thenReturn("jwt-token");
        Instant expiry = Instant.now().plusSeconds(3600);
        when(jwtService.extractExpiration("jwt-token")).thenReturn(expiry);
        when(userMapper.toSummaryResponse(user)).thenReturn(new UserSummaryResponse("admin", "Quản lý", "admin"));

        LoginResponse response = authService.login(new LoginRequest("admin", "123456"));

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.expiresAt()).isEqualTo(expiry);
        assertThat(response.user().username()).isEqualTo("admin");
    }

    @Test
    void login_missingFields_throwsBadRequest() {
        assertThatThrownBy(() -> authService.login(new LoginRequest("", "123456")))
                .isInstanceOf(BadRequestException.class)
                .satisfies(ex -> assertThat(((BadRequestException) ex).getCode()).isEqualTo("MISSING_FIELDS"));
    }

    @Test
    void login_userNotFound_throwsInvalidCredentials() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("ghost", "123456")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void login_wrongPassword_throwsInvalidCredentials() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("admin", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void logout_revokesToken() {
        authService.logout("jwt-token");

        verify(tokenBlacklistService).revoke("jwt-token");
    }

    @Test
    void me_userNotFound_throwsNotFound() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.me("ghost")).isInstanceOf(NotFoundException.class);
    }
}