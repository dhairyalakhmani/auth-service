package com.dhairya.auth_service.service;

import com.dhairya.auth_service.config.SecurityConfig;
import com.dhairya.auth_service.dto.LoginRequest;
import com.dhairya.auth_service.dto.LoginResponse;
import com.dhairya.auth_service.dto.RegisterRequest;
import com.dhairya.auth_service.dto.RegisterResponse;
import com.dhairya.auth_service.entity.User;
import com.dhairya.auth_service.exception.EmailAlreadyExistsException;
import com.dhairya.auth_service.exception.InvalidCredentialsException;
import com.dhairya.auth_service.repository.UserRepository;
import com.dhairya.auth_service.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String hashPassword(String password){
        return passwordEncoder.encode(password);
    }
    public void validateEmailUniqueness(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Email is already registered");
        }
    }
    @Transactional
    public RegisterResponse register(RegisterRequest registerRequest){
        validateEmailUniqueness(registerRequest.getEmail());
        String hashedPass = hashPassword(registerRequest.getPassword());
        User user = new User(registerRequest.getName(), registerRequest.getEmail(), hashedPass);
        User savedUser = userRepository.save(user);
        return new RegisterResponse(savedUser.getId(), savedUser.getName(), savedUser.getEmail());
    }

    public LoginResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail()).orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        boolean authorized = passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash());
        if (!authorized) throw new InvalidCredentialsException("Invalid email or password");
        String token = jwtService.generateAccessToken(user.getId());
        System.out.println(token);
        return new LoginResponse(user.getId(), user.getName(), user.getEmail());
    }
}
