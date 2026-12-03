package com.lynkster.backend.security;

import com.lynkster.backend.common.response.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class CsrfProtectionFilter extends OncePerRequestFilter {

    private static final Set<String> PROTECTED_ENDPOINTS = Set.of(
            "/auth/login",
            "/auth/refresh-token",
            "/auth/logout"
    );

    private final ObjectMapper objectMapper;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    /**
     * Validates the origin of cookie-based authentication requests
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Extract the origin from the request
        String origin = request.getHeader(HttpHeaders.ORIGIN);

        // Reject requests from missing or untrusted origins
        if (origin == null || !frontendUrl.equals(origin)) {

            log.warn("CSRF validation failed for request: {}", request.getRequestURI());

            sendForbiddenResponse(request, response);
            return;
        }

        // Continue processing the request
        filterChain.doFilter(request, response);
    }

    /**
     * Skips CSRF validation for requests that do not require it
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        // Get the request path without the context path
        String path = request.getServletPath();

        // Only validate POST requests to protected endpoints
        return !HttpMethod.POST.matches(request.getMethod())
                || !PROTECTED_ENDPOINTS.contains(path);
    }

    /**
     * Returns a forbidden response when CSRF validation fails
     */
    private void sendForbiddenResponse(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        HttpStatus status = HttpStatus.FORBIDDEN;

        // Build the forbidden error response
        ErrorResponse error = ErrorResponse.response(
                "CSRF validation failed",
                status.value(),
                request.getRequestURI(),
                null
        );

        // Configure the HTTP response
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // Write the error response as JSON
        objectMapper.writeValue(response.getOutputStream(), error);
    }

}
