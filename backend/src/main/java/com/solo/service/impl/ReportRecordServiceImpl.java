package com.solo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.solo.common.BusinessException;
import com.solo.common.Constants;
import com.solo.entity.ReportRecord;
import com.solo.entity.User;
import com.solo.mapper.ReportRecordMapper;
import com.solo.mapper.UserMapper;
import com.solo.service.ReportRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReportRecordServiceImpl extends ServiceImpl<ReportRecordMapper, ReportRecord>
        implements ReportRecordService {

    private final ReportRecordMapper mapper;
    private final UserMapper userMapper;

    @Override
    public void submitReport(Long reporterId, String targetType, Long targetId, String reasonType, String content) {
        // 验证目标类型
        if (!isValidTargetType(targetType)) {
            throw new BusinessException(400, "Invalid target type");
        }

        // 验证原因类型
        if (!isValidReasonType(reasonType)) {
            throw new BusinessException(400, "Invalid reason type");
        }

        // 防止自我举报
        if (Constants.REPORT_TARGET_TYPE_USER.equals(targetType) && reporterId.equals(targetId)) {
            throw new BusinessException(400, "Cannot report yourself");
        }

        ReportRecord record = ReportRecord.builder()
                .reporterId(reporterId)
                .targetType(targetType)
                .targetId(targetId)
                .reasonType(reasonType)
                .content(content)
                .processStatus(Constants.REPORT_PROCESS_STATUS_PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        mapper.insert(record);
    }

    @Override
    public IPage<ReportRecord> pageUserReports(Long userId, int page, int size) {
        LambdaQueryWrapper<ReportRecord> queryWrapper =
                new LambdaQueryWrapper<ReportRecord>()
                        .eq(ReportRecord::getReporterId, userId)
                        .orderByDesc(ReportRecord::getCreatedAt);

        return mapper.selectPage(new Page<>(page, size), queryWrapper);
    }

    @Override
    public IPage<ReportRecord> pagePendingReports(int page, int size) {
        LambdaQueryWrapper<ReportRecord> queryWrapper =
                new LambdaQueryWrapper<ReportRecord>()
                        .eq(ReportRecord::getProcessStatus, Constants.REPORT_PROCESS_STATUS_PENDING)
                        .orderByAsc(ReportRecord::getCreatedAt);

        return mapper.selectPage(new Page<>(page, size), queryWrapper);
    }

    @Override
    public void processReport(Long reportId, String action, Long processorId, String resultNote) {
        // 验证处理动作
        if (!isValidAction(action)) {
            throw new BusinessException(400, "Invalid action");
        }

        ReportRecord record = mapper.selectById(reportId);
        if (record == null) {
            throw new BusinessException(404, "Report not found");
        }

        if (!Constants.REPORT_PROCESS_STATUS_PENDING.equals(record.getProcessStatus())) {
            throw new BusinessException(400, "Report has already been processed");
        }

        // 更新处理记录
        record.setProcessStatus(Constants.REPORT_PROCESS_STATUS_PROCESSED);
        record.setProcessorId(processorId);
        record.setProcessedAt(LocalDateTime.now());
        record.setResultNote(resultNote);
        mapper.updateById(record);

        // 根据处理动作执行相应的业务逻辑
        if (Constants.REPORT_ACTION_BAN.equals(action)) {
            banUser(record.getTargetId());
        } else if (Constants.REPORT_ACTION_REMOVE.equals(action)) {
            // 移除内容，具体逻辑由前端处理
        }
    }

    private boolean isValidTargetType(String targetType) {
        return Constants.REPORT_TARGET_TYPE_USER.equals(targetType)
                || Constants.REPORT_TARGET_TYPE_CLUB.equals(targetType)
                || Constants.REPORT_TARGET_TYPE_ARTICLE.equals(targetType)
                || Constants.REPORT_TARGET_TYPE_RECRUITMENT.equals(targetType)
                || Constants.REPORT_TARGET_TYPE_MESSAGE.equals(targetType);
    }

    private boolean isValidReasonType(String reasonType) {
        return Constants.REPORT_REASON_TYPE_SPAM.equals(reasonType)
                || Constants.REPORT_REASON_TYPE_ILLEGAL.equals(reasonType)
                || Constants.REPORT_REASON_TYPE_ABUSE.equals(reasonType)
                || Constants.REPORT_REASON_TYPE_MISLEADING.equals(reasonType)
                || Constants.REPORT_REASON_TYPE_OTHER.equals(reasonType);
    }

    private boolean isValidAction(String action) {
        return Constants.REPORT_ACTION_APPROVE.equals(action)
                || Constants.REPORT_ACTION_REJECT.equals(action)
                || Constants.REPORT_ACTION_BAN.equals(action)
                || Constants.REPORT_ACTION_REMOVE.equals(action);
    }

    private void banUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setStatus(Constants.USER_STATUS_BANNED);
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(user);
        }
    }
}
