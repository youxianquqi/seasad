package com.solo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.solo.common.ApiResponse;
import com.solo.common.BusinessException;
import com.solo.common.Constants;
import com.solo.service.ClubService;
import com.solo.entity.User;
import com.solo.mapper.UserMapper;
import com.solo.service.RecruitmentService;
import com.solo.service.UserService;
import com.solo.service.ClubCertificationService;
import com.solo.service.ReportRecordService;
import com.solo.utils.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final RecruitmentService recruitmentService;
    private final ClubService clubService;
    private final UserMapper userMapper;
    private final UserService userService;
    private final ClubCertificationService clubCertificationService;
    private final ReportRecordService reportRecordService;

    @GetMapping("/recruitments/pending")
    public ApiResponse<?> pendingRecruitments() {
        return ApiResponse.success(recruitmentService.pendingAudit());
    }

    @GetMapping("/clubs/pending")
    public ApiResponse<?> pendingClubCertifications() {
        return ApiResponse.success(clubService.pendingCertification());
    }

    @PostMapping("/recruitments/{id}/audit")
    public ApiResponse<?> auditRecruitment(@PathVariable Long id, @RequestParam String status) {
        if (!Constants.AUDIT_STATUS_APPROVED.equals(status) && !Constants.AUDIT_STATUS_REJECTED.equals(status)) {
            throw new BusinessException("status must be approved or rejected");
        }
        recruitmentService.updateAuditStatus(id, status);
        return ApiResponse.success(null, "Audit updated");
    }

    @PostMapping("/clubs/{id}/certification")
    public ApiResponse<?> auditClubCertification(@PathVariable Long id, @RequestParam String status) {
        if (!Constants.CERT_STATUS_APPROVED.equals(status) && !Constants.CERT_STATUS_REJECTED.equals(status)) {
            throw new BusinessException("status must be approved or rejected");
        }
        clubService.auditCertification(id, status);
        return ApiResponse.success(null, "Club certification updated");
    }

    @GetMapping("/users")
    public ApiResponse<?> users() {
        List<User> users = userMapper.selectList(null).stream().map(userService::sanitize).toList();
        return ApiResponse.success(users);
    }

    @PostMapping("/users/{id}/ban")
    public ApiResponse<?> banUser(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "User not found");
        }
        user.setStatus(Constants.USER_STATUS_BANNED);
        userMapper.updateById(user);
        return ApiResponse.success(null, "User banned");
    }

    @PostMapping("/users/{id}/unban")
    public ApiResponse<?> unbanUser(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "User not found");
        }
        user.setStatus(Constants.USER_STATUS_ACTIVE);
        userMapper.updateById(user);
        return ApiResponse.success(null, "User unbanned");
    }

    @GetMapping("/clubs/certifications/pending")
    public ApiResponse<?> pendingCertifications(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        IPage<?> certifications = clubCertificationService.pagePendingCertifications(page, size);
        return ApiResponse.success(certifications);
    }

    @PostMapping("/clubs/certifications/{id}/review")
    public ApiResponse<?> reviewCertification(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String remark) {
        Long userId = AuthUtils.currentUserId();
        clubCertificationService.reviewCertification(id, status, userId, remark);
        return ApiResponse.success(null, "Certification reviewed");
    }

    @GetMapping("/reports")
    public ApiResponse<?> pendingReports(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        IPage<?> reports = reportRecordService.pagePendingReports(page, size);
        return ApiResponse.success(reports);
    }

    @PostMapping("/reports/{id}/process")
    public ApiResponse<?> processReport(
            @PathVariable Long id,
            @RequestParam String action,
            @RequestParam(required = false) String resultNote) {
        Long userId = AuthUtils.currentUserId();
        reportRecordService.processReport(id, action, userId, resultNote);
        return ApiResponse.success(null, "Report processed");
    }
}
