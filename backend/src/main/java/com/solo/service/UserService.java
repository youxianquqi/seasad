package com.solo.service;

import com.solo.dto.LoginRequest;
import com.solo.dto.RegisterRequest;
import com.solo.entity.User;

public interface UserService {
    User register(RegisterRequest request);
    User login(LoginRequest request);
    User getUserById(Long id);
    User getUserByEmail(String email);
    User updateProfile(Long id, User user);
    User sanitize(User user);
}
