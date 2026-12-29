package com.lockin.api.auth;

import com.lockin.api.auth.dto.AuthResponse;
import com.lockin.api.auth.dto.LoginRequest;
import com.lockin.api.auth.dto.RegisterRequest;
import com.lockin.api.auth.dto.UserDto;
import com.lockin.api.common.BadRequestException;
import com.lockin.api.common.NotFoundException;
import com.lockin.api.common.UnauthorizedException;
import com.lockin.api.user.User;
import com.lockin.api.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("Email already used");
        }
        User user = new User(request.fullName().trim(), email, passwordEncoder.encode(request.password()));
        return issueToken(userRepository.save(user));
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new UnauthorizedException("Wrong email or password"));
        return issueToken(user);
    }

    public void logout(Long userId) {
        findUser(userId).setApiToken(null);
    }

    @Transactional(readOnly = true)
    public UserDto me(Long userId) {
        return UserDto.from(findUser(userId));
    }

    private AuthResponse issueToken(User user) {
        String token = UUID.randomUUID().toString();
        user.setApiToken(token);
        return new AuthResponse(token, UserDto.from(user));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
    }
}
