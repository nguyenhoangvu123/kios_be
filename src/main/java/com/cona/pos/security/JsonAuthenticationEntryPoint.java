package com.cona.pos.security;

import com.cona.pos.dto.response.ApiErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Chạy ở tầng Security filter chain (trước DispatcherServlet), nên
 * GlobalExceptionHandler (@RestControllerAdvice, chỉ bắt exception trong tầng
 * MVC) không xử lý được request thiếu/sai token — phải tự viết JSON response
 * ở đây để giữ đúng envelope lỗi chuẩn mục 1.2 API_SPEC.md.
 */
@Component
@RequiredArgsConstructor
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException authException) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(),
                ApiErrorResponse.of("UNAUTHORIZED", "Token không hợp lệ hoặc đã hết hạn"));
    }
}