package com.solo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.solo.common.ApiResponse;
import com.solo.service.ReportRecordService;
import com.solo.utils.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportRecordService reportRecordService;

    @PostMapping
    public ApiResponse<?> submitReport(@RequestBody Map<String, Object> request) {
        Long reporterId = AuthUtils.currentUserId();
        String targetType = (String) request.get("targetType");
        Long targetId = ((Number) request.get("targetId")).longValue();
        String reasonType = (String) request.get("reasonType");
        String content = (String) request.get("content");

        reportRecordService.submitReport(reporterId, targetType, targetId, reasonType, content);
        return ApiResponse.success(null, "Report submitted");
    }

    @GetMapping("/mine")
    public ApiResponse<?> myReports(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        Long userId = AuthUtils.currentUserId();
        IPage<?> reports = reportRecordService.pageUserReports(userId, page, size);
        return ApiResponse.success(reports);
    }
}
