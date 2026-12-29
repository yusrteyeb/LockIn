package com.lockin.api.config;

import com.lockin.api.user.User;
import com.lockin.api.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Optional;

/**
 * Reads "Authorization: Bearer <token>", finds the matching user and stores its id
 * in the request attribute {@link #USER_ID}. Controllers read it with
 * {@code @RequestAttribute(AuthInterceptor.USER_ID) Long userId}.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String USER_ID = "currentUserId";
    private static final String BEARER = "Bearer ";

    private final UserRepository userRepository;

    public AuthInterceptor(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER)) {
            return reject(response, "Missing token");
        }
        Optional<User> user = userRepository.findByApiToken(header.substring(BEARER.length()).trim());
        if (user.isEmpty()) {
            return reject(response, "Invalid or expired token");
        }
        request.setAttribute(USER_ID, user.get().getId());
        return true;
    }

    private boolean reject(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
        return false;
    }
}
