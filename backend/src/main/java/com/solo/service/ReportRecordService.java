package com.solo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.solo.entity.ReportRecord;

import java.util.Map;

public interface ReportRecordService extends IService<ReportRecord> {
    /**
     * 提交举报
     */
    void submitReport(Long reporterId, String targetType, Long targetId, String reasonType, String content);

    /**
     * 获取用户的举报列表
     */
    IPage<ReportRecord> pageUserReports(Long userId, int page, int size);

    /**
     * 分页查询待处理的举报（管理员）
     */
    IPage<ReportRecord> pagePendingReports(int page, int size);

    /**
     * 处理举报（管理员）
     */
    void processReport(Long reportId, String action, Long processorId, String resultNote);
}
