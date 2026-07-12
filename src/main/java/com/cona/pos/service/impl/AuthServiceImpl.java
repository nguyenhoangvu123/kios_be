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
import com.cona.pos.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;
    private final UserMapper userMapper;

    @Override
    public LoginResponse login(LoginRequest request) {
        if (isBlank(request.username()) || isBlank(request.password())) {
            throw new BadRequestException("MISSING_FIELDS", "Nhập đầy đủ tên đăng nhập và mật khẩu");
        }

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new InvalidCredentialsException("Sai tên đăng nhập hoặc mật khẩu"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Sai tên đăng nhập hoặc mật khẩu");
        }

        String token = jwtService.generateToken(new SecurityUser(user));
        return new LoginResponse(token, jwtService.extractExpiration(token), userMapper.toSummaryResponse(user));
    }

    @Override
    public void logout(String token) {
        tokenBlacklistService.revoke(token);
    }

    @Override
    public UserSummaryResponse me(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng"));
        return userMapper.toSummaryResponse(user);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}