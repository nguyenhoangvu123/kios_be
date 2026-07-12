package com.cona.pos.service;

import com.cona.pos.dto.request.LoginRequest;
import com.cona.pos.dto.response.LoginResponse;
import com.cona.pos.dto.response.UserSummaryResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    void logout(String token);

    UserSummaryResponse me(String username);
}