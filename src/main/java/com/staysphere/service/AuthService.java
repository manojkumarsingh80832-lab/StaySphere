package com.staysphere.service;

import com.staysphere.dto.AuthResponse;
import com.staysphere.dto.LoginRequest;
import com.staysphere.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}