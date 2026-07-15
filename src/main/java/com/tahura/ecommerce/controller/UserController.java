package com.tahura.ecommerce.controller;

import com.tahura.ecommerce.dto.LoginRequest;
import com.tahura.ecommerce.dto.LoginResponse;
import com.tahura.ecommerce.dto.UserRequest;
import com.tahura.ecommerce.dto.UserResponse;
import com.tahura.ecommerce.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.tahura.ecommerce.dto.LoginRequest;
import com.tahura.ecommerce.dto.LoginResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public UserResponse register(@Valid @RequestBody UserRequest request) {

        return userService.register(request);

    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }
}