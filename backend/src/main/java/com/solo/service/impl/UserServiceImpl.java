package com.solo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.solo.common.BusinessException;
import com.solo.common.Constants;
import com.solo.dto.LoginRequest;
import com.solo.dto.RegisterRequest;
import com.solo.entity.User;
import com.solo.mapper.UserMapper;
import com.solo.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User register(RegisterRequest request) {
        if (request.getEmail() == null || request.getPassword() == null || request.getRole() == null) {
            throw new BusinessException("Email, password and role are required");
        }
        if (userMapper.findByEmail(request.getEmail()) != null) {
            throw new BusinessException("Email already registered");
        }

        String role = request.getRole();
        if (!Constants.ROLE_STUDENT.equals(role) && !Constants.ROLE_ORGANIZATION.equals(role)) {
            throw new BusinessException("Unsupported role");
        }
        if (Constants.ROLE_STUDENT.equals(role) && (request.getSchool() == null || request.getSchool().isBlank())) {
            throw new BusinessException("School is required for student registration");
        }
        if (Constants.ROLE_ORGANIZATION.equals(role) && (request.getOrgType() == null || request.getOrgType().isBlank())) {
            throw new BusinessException("orgType is required for organization registration");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .nickname(request.getNickname())
                .role(role)
                .school(request.getSchool())
                .orgType(request.getOrgType())
                .status(Constants.USER_STATUS_ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        save(user);
        return sanitize(user);
    }

    @Override
    public User login(LoginRequest request) {
        User user = userMapper.findByEmail(request.getEmail());
        if (user == null) {
            throw new BusinessException("User not found");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("Invalid password");
        }
        if (!Constants.USER_STATUS_ACTIVE.equals(user.getStatus())) {
            throw new BusinessException(403, "User is banned");
        }

        user.setLastLoginAt(LocalDateTime.now());
        updateById(user);
        return sanitize(user);
    }

    @Override
    public User getUserById(Long id) {
        return sanitize(getById(id));
    }

    @Override
    public User getUserByEmail(String email) {
        return sanitize(userMapper.findByEmail(email));
    }

    @Override
    public User updateProfile(Long id, User user) {
        User existing = getById(id);
        if (existing == null) {
            throw new BusinessException(404, "User not found");
        }
        if (user.getNickname() != null) {
            existing.setNickname(user.getNickname());
        }
        if (user.getAvatar() != null) {
            existing.setAvatar(user.getAvatar());
        }
        if (Constants.ROLE_STUDENT.equals(existing.getRole()) && user.getSchool() != null) {
            existing.setSchool(user.getSchool());
        }
        if (Constants.ROLE_ORGANIZATION.equals(existing.getRole()) && user.getOrgType() != null) {
            existing.setOrgType(user.getOrgType());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        updateById(existing);
        return sanitize(existing);
    }

    @Override
    public User sanitize(User user) {
        if (user == null) {
            return null;
        }
        user.setPassword(null);
        return user;
    }
}
