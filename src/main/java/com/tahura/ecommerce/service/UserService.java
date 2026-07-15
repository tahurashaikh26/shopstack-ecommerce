package com.tahura.ecommerce.service;

import com.tahura.ecommerce.dto.LoginRequest;
import com.tahura.ecommerce.dto.LoginResponse;
import com.tahura.ecommerce.dto.UserRequest;
import com.tahura.ecommerce.dto.UserResponse;

public interface UserService {

    UserResponse register(UserRequest request);
    LoginResponse login(LoginRequest request);

}