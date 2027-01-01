package com.staysphere.service;

import com.staysphere.dto.RegisterRequest;
import com.staysphere.entity.User;

public interface UserService {

    User registerUser(RegisterRequest request);

    User getUserById(Long id);

    User getUserByEmail(String email);
}