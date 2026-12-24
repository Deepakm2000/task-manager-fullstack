package com.deepak.taskManager.service;

import com.deepak.taskManager.dto.AuthResponse;
import com.deepak.taskManager.dto.LoginRequest;
import com.deepak.taskManager.dto.RegisterRequest;
import com.deepak.taskManager.entity.Role;
import com.deepak.taskManager.entity.User;
import com.deepak.taskManager.exception.DuplicateResourceException;
import com.deepak.taskManager.repository.UserRepository;
import com.deepak.taskManager.security.CustomUserDetailsService;
import com.deepak.taskManager.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new DuplicateResourceException("Email already registered: " + req.email());
        }
        User user = new User();
        user.setName(req.name());
        user.setEmail(req.email());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRole(Role.USER);                       // new sign-ups are never ADMIN
        userRepository.save(user);
        return buildResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        // Throws BadCredentialsException if email/password are wrong
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        User user = userRepository.findByEmail(req.email()).orElseThrow();
        return buildResponse(user);
    }

    private AuthResponse buildResponse(User user) {
        String token = jwtService.generateToken(userDetailsService.loadUserByUsername(user.getEmail()));
        return new AuthResponse(token, user.getName(), user.getEmail(), user.getRole().name());
    }
}