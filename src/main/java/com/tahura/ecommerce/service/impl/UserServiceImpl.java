package com.tahura.ecommerce.service.impl;

import com.tahura.ecommerce.dto.LoginRequest;
import com.tahura.ecommerce.dto.LoginResponse;
import com.tahura.ecommerce.entity.Role;
import com.tahura.ecommerce.exception.InvalidCredentialsException;
import com.tahura.ecommerce.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.tahura.ecommerce.dto.LoginRequest;
import com.tahura.ecommerce.dto.LoginResponse;
import com.tahura.ecommerce.dto.UserRequest;
import com.tahura.ecommerce.dto.UserResponse;
import com.tahura.ecommerce.entity.User;
import com.tahura.ecommerce.exception.EmailAlreadyExistException;
import com.tahura.ecommerce.repository.UserRepository;
import com.tahura.ecommerce.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public UserResponse register(UserRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistException("Email already exists");
        }
        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CUSTOMER);   // Default role

        userRepository.save(user);

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new InvalidCredentialsException("Invalid Email or Password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid Email or Password");
        }

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        return new LoginResponse(token);
    }
}