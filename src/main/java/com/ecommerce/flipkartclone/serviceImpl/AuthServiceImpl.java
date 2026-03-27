package com.ecommerce.flipkartclone.serviceImpl;

import com.ecommerce.flipkartclone.config.JwtService;
import com.ecommerce.flipkartclone.dto.AuthRequest;
import com.ecommerce.flipkartclone.dto.AuthResponse;
import com.ecommerce.flipkartclone.dto.RegisterRequest;
import com.ecommerce.flipkartclone.dto.UserResponse;
import com.ecommerce.flipkartclone.entity.Role;
import com.ecommerce.flipkartclone.entity.User;
import com.ecommerce.flipkartclone.exception.BadRequestException;
import com.ecommerce.flipkartclone.repository.UserRepository;
import com.ecommerce.flipkartclone.service.AuthService;
import com.ecommerce.flipkartclone.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;    // BCrypt from SecurityConfig
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;


    @Override
    public UserResponse register(RegisterRequest request) {
        // 1. Check duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered: " + request.getEmail());
        }

        // 2. Build user — password is BCrypt hashed, NEVER plain text
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))  // KEY LINE
                .mobile(request.getMobile())
                .role(Role.ROLE_CUSTOMER)    // new users are customers by default
                .build();

        User saved = userRepository.save(user);
        return UserMapper.toResponse(saved);
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        // 1. AuthenticationManager does two things automatically:
        //    a) Loads user by email via UserDetailsService
        //    b) Compares BCrypt hash with the provided password
        //    If either fails, it throws BadCredentialsException
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. If we reach here, credentials are valid — load the user and generate token
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        String token = jwtService.generateToken(user);   // user implements UserDetails

        return new AuthResponse(token, user.getEmail(), user.getRole().name());
    }
}