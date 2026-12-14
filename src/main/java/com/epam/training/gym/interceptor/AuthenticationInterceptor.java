package com.epam.training.gym.interceptor;

import com.epam.training.gym.service.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    private final AuthenticationService authenticationService;

    public AuthenticationInterceptor(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

        String path = request.getRequestURI().substring(request.getContextPath().length());

        if ("POST".equals(request.getMethod()) && ("/api/v1/trainees".equals(path) || "/api/v1/trainers".equals(path))) {
            return true;
        }

        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");

        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorization == null || !authorization.regionMatches(true, 0, "Basic ", 0, 6)) {
            throw new SecurityException("Authentication required");
        }

        String credentials;

        try {
            credentials = new String(Base64.getDecoder().decode(authorization.substring(6)), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new SecurityException("Invalid credentials");
        }

        String[] parts = credentials.split(":", 2);

        if (parts.length != 2 || !authenticationService.login(parts[0], parts[1])) {
            throw new SecurityException("Invalid credentials");
        }

        return true;
    }
}
