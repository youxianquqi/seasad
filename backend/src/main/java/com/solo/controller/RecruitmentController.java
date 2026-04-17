package com.solo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.solo.common.ApiResponse;
import com.solo.common.Constants;
import com.solo.entity.Recruitment;
import com.solo.entity.RecruitmentApplication;
import com.solo.service.RecruitmentService;
import com.solo.utils.AuthUtils;
import com.solo.vo.RecruitmentStats;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/recruitments")
@RequiredArgsConstructor
public class RecruitmentController {

    private final RecruitmentService recruitmentService;

    @GetMapping
    public ApiResponse<?> listRecruitments(@RequestParam(required = false) String type) {
        List<Recruitment> recruitments = recruitmentService.listRecruitments(type);
        return ApiResponse.success(recruitments);
    }

    @GetMapping("/{id}")
    public ApiResponse<?> getRecruitmentDetail(@PathVariable Long id) {
        Recruitment recruitment = recruitmentService.detail(id);
        if (!Constants.AUDIT_STATUS_APPROVED.equals(recruitment.getAuditStatus())) {
            return ApiResponse.error(404, "Recruitment not found");
        }
        return ApiResponse.success(recruitment);
    }

    @PostMapping
    public ApiResponse<?> createRecruitment(@RequestBody Recruitment recruitment) {
        AuthUtils.requireRole(Constants.ROLE_ORGANIZATION);
        Long userId = AuthUtils.currentUserId();
        Recruitment created = recruitmentService.createRecruitment(recruitment, userId, Constants.ROLE_ORGANIZATION);
        return ApiResponse.success(created, "Recruitment created");
    }

    @PostMapping("/{id}/apply")
    public ApiResponse<?> applyRecruitment(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> application) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        recruitmentService.apply(id, userId, application);
        return ApiResponse.success(null, "Application submitted");
    }

    @PostMapping("/{id}/close")
    public ApiResponse<?> closeRecruitment(@PathVariable Long id) {
        Long userId = AuthUtils.currentUserId();
        recruitmentService.closeRecruitment(id, userId);
        return ApiResponse.success(null, "Recruitment closed");
    }

    @PostMapping("/{id}/reopen")
    public ApiResponse<?> reopenRecruitment(@PathVariable Long id) {
        Long userId = AuthUtils.currentUserId();
        recruitmentService.reopenRecruitment(id, userId);
        return ApiResponse.success(null, "Recruitment reopened");
    }

    @GetMapping("/{id}/applications")
    public ApiResponse<?> listApplications(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        Long userId = AuthUtils.currentUserId();
        // 只有招募发布者能查看投递
        Recruitment recruitment = recruitmentService.detail(id);
        if (!recruitment.getPublisherId().equals(userId)) {
            return ApiResponse.error(403, "Forbidden");
        }
        IPage<RecruitmentApplication> applications = recruitmentService.listApplications(id, page, size);
        return ApiResponse.success(applications, "Applications");
    }

    @PostMapping("/applications/{appId}/review")
    public ApiResponse<?> reviewApplication(
            @PathVariable Long appId,
            @RequestParam String status) {
        Long userId = AuthUtils.currentUserId();
        recruitmentService.reviewApplication(appId, status, userId);
        return ApiResponse.success(null, "Application reviewed");
    }
    
    @GetMapping("/mine")
    public ApiResponse<?> getMyRecruitments(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = AuthUtils.currentUserId();
        AuthUtils.requireRole(Constants.ROLE_ORGANIZATION);
        
        IPage<Recruitment> result = recruitmentService.getMyRecruitments(userId, page, size);
        return ApiResponse.success(result, "My recruitments");
    }
    
    @GetMapping("/{id}/stats")
    public ApiResponse<?> getRecruitmentStats(@PathVariable Long id) {
        RecruitmentStats stats = recruitmentService.getRecruitmentStats(id);
        return ApiResponse.success(stats, "Recruitment statistics");
    }
}
