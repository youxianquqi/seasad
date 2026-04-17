package com.solo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.solo.common.BusinessException;
import com.solo.common.Constants;
import com.solo.entity.Recruitment;
import com.solo.entity.RecruitmentApplication;
import com.solo.mapper.RecruitmentApplicationMapper;
import com.solo.mapper.RecruitmentMapper;
import com.solo.service.RecruitmentService;
import com.solo.vo.RecruitmentStats;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecruitmentServiceImpl extends ServiceImpl<RecruitmentMapper, Recruitment> implements RecruitmentService {

    private final RecruitmentApplicationMapper recruitmentApplicationMapper;

    @Override
    public Recruitment createRecruitment(Recruitment recruitment, Long publisherId, String publisherType) {
        if (recruitment.getTitle() == null || recruitment.getTitle().isBlank()) {
            throw new BusinessException("title is required");
        }
        if (recruitment.getType() == null || recruitment.getType().isBlank()) {
            throw new BusinessException("type is required");
        }
        if (!Constants.RECRUITMENT_TYPE_INTERNSHIP.equals(recruitment.getType())
                && !Constants.RECRUITMENT_TYPE_RECRUITMENT.equals(recruitment.getType())
                && !Constants.RECRUITMENT_TYPE_TASK.equals(recruitment.getType())
                && !Constants.RECRUITMENT_TYPE_COOPERATION.equals(recruitment.getType())) {
            throw new BusinessException("unsupported recruitment type");
        }
        if (recruitment.getDeadline() != null && recruitment.getDeadline().isBefore(LocalDateTime.now())) {
            throw new BusinessException("deadline must be in the future");
        }
        recruitment.setPublisherId(publisherId);
        recruitment.setPublisherType(publisherType);
        recruitment.setStatus(Constants.RECRUITMENT_STATUS_PUBLISHED);
        recruitment.setAuditStatus(Constants.AUDIT_STATUS_PENDING);
        recruitment.setCreatedAt(LocalDateTime.now());
        recruitment.setUpdatedAt(LocalDateTime.now());
        save(recruitment);
        return recruitment;
    }

    @Override
    public List<Recruitment> listRecruitments(String type) {
        var query = lambdaQuery().eq(Recruitment::getAuditStatus, Constants.AUDIT_STATUS_APPROVED);
        if (type == null || type.isBlank()) {
            return query.orderByDesc(Recruitment::getCreatedAt).list();
        }
        return query.eq(Recruitment::getType, type).orderByDesc(Recruitment::getCreatedAt).list();
    }

    @Override
    public Recruitment detail(Long id) {
        Recruitment recruitment = getById(id);
        if (recruitment == null) {
            throw new BusinessException(404, "Recruitment not found");
        }
        return recruitment;
    }

    @Override
    public void apply(Long recruitmentId, Long applicantId, Map<String, Object> application) {
        Recruitment recruitment = getById(recruitmentId);
        if (recruitment == null) {
            throw new BusinessException(404, "Recruitment not found");
        }
        if (!Constants.AUDIT_STATUS_APPROVED.equals(recruitment.getAuditStatus())) {
            throw new BusinessException(400, "Recruitment is not open for application");
        }
        if (applicantId.equals(recruitment.getPublisherId())) {
            throw new BusinessException(400, "Cannot apply to your own recruitment");
        }
        if (recruitment.getDeadline() != null && recruitment.getDeadline().isBefore(LocalDateTime.now())) {
            throw new BusinessException(400, "Recruitment deadline has passed");
        }
        boolean exists = recruitmentApplicationMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<RecruitmentApplication>()
                        .eq("recruitment_id", recruitmentId)
                        .eq("applicant_id", applicantId)
        ) > 0;
        if (exists) {
            throw new BusinessException("Already applied");
        }
        String note = application == null ? null : String.valueOf(application.getOrDefault("note", ""));
        recruitmentApplicationMapper.insert(RecruitmentApplication.builder()
                .recruitmentId(recruitmentId)
                .applicantId(applicantId)
                .note(note)
                .status(Constants.RECRUITMENT_APPLICATION_SUBMITTED)
                .createdAt(LocalDateTime.now())
                .build());
    }

    @Override
    public List<Recruitment> pendingAudit() {
        return lambdaQuery()
                .eq(Recruitment::getAuditStatus, Constants.AUDIT_STATUS_PENDING)
                .orderByAsc(Recruitment::getCreatedAt)
                .list();
    }

    @Override
    public void updateAuditStatus(Long id, String auditStatus) {
        Recruitment recruitment = detail(id);
        recruitment.setAuditStatus(auditStatus);
        recruitment.setUpdatedAt(LocalDateTime.now());
        updateById(recruitment);
    }

    @Override
    public void closeRecruitment(Long recruitmentId, Long userId) {
        Recruitment recruitment = getById(recruitmentId);
        if (recruitment == null) {
            throw new BusinessException(404, "Recruitment not found");
        }
        if (!recruitment.getPublisherId().equals(userId)) {
            throw new BusinessException(403, "Only publisher can close recruitment");
        }
        if (!Constants.RECRUITMENT_STATUS_OPEN.equals(recruitment.getStatus()) 
            && !Constants.RECRUITMENT_STATUS_PUBLISHED.equals(recruitment.getStatus())) {
            throw new BusinessException(400, "Recruitment is already closed");
        }
        recruitment.setStatus(Constants.RECRUITMENT_STATUS_CLOSED);
        recruitment.setUpdatedAt(LocalDateTime.now());
        updateById(recruitment);
    }

    @Override
    public void reopenRecruitment(Long recruitmentId, Long userId) {
        Recruitment recruitment = getById(recruitmentId);
        if (recruitment == null) {
            throw new BusinessException(404, "Recruitment not found");
        }
        if (!recruitment.getPublisherId().equals(userId)) {
            throw new BusinessException(403, "Only publisher can reopen recruitment");
        }
        if (!Constants.RECRUITMENT_STATUS_CLOSED.equals(recruitment.getStatus())) {
            throw new BusinessException(400, "Can only reopen closed recruitment");
        }
        recruitment.setStatus(Constants.RECRUITMENT_STATUS_OPEN);
        recruitment.setUpdatedAt(LocalDateTime.now());
        updateById(recruitment);
    }

    @Override
    public IPage<RecruitmentApplication> listApplications(Long recruitmentId, int page, int size) {
        Recruitment recruitment = getById(recruitmentId);
        if (recruitment == null) {
            throw new BusinessException(404, "Recruitment not found");
        }
        LambdaQueryWrapper<RecruitmentApplication> queryWrapper = new LambdaQueryWrapper<RecruitmentApplication>()
                .eq(RecruitmentApplication::getRecruitmentId, recruitmentId)
                .orderByDesc(RecruitmentApplication::getCreatedAt);

        return recruitmentApplicationMapper.selectPage(new Page<>(page, size), queryWrapper);
    }

    @Override
    public void reviewApplication(Long applicationId, String status, Long userId) {
        RecruitmentApplication application = recruitmentApplicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException(404, "Application not found");
        }

        Recruitment recruitment = getById(application.getRecruitmentId());
        if (recruitment == null) {
            throw new BusinessException(404, "Recruitment not found");
        }

        // 验证当前用户是发布者
        if (!recruitment.getPublisherId().equals(userId)) {
            throw new BusinessException(403, "Only publisher can review applications");
        }

        // 验证状态有效
        if (!Constants.RECRUITMENT_APPLICATION_ACCEPTED.equals(status) 
            && !Constants.RECRUITMENT_APPLICATION_REJECTED.equals(status)) {
            throw new BusinessException(400, "Invalid application status");
        }

        // 防止重复审核
        if (!Constants.RECRUITMENT_APPLICATION_SUBMITTED.equals(application.getStatus())
            && !Constants.RECRUITMENT_APPLICATION_PENDING.equals(application.getStatus())) {
            throw new BusinessException(400, "Application has already been reviewed");
        }

        application.setStatus(status);
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewedBy(userId);
        recruitmentApplicationMapper.updateById(application);
    }
    
    @Override
    public IPage<Recruitment> getMyRecruitments(Long publisherId, int page, int size) {
        LambdaQueryWrapper<Recruitment> queryWrapper = new LambdaQueryWrapper<Recruitment>()
                .eq(Recruitment::getPublisherId, publisherId)
                .orderByDesc(Recruitment::getCreatedAt);
        
        return baseMapper.selectPage(new Page<>(page, size), queryWrapper);
    }
    
    @Override
    public RecruitmentStats getRecruitmentStats(Long recruitmentId) {
        Recruitment recruitment = baseMapper.selectById(recruitmentId);
        if (recruitment == null) {
            throw new BusinessException(404, "Recruitment not found");
        }
        
        // 统计各状态的投递数
        LambdaQueryWrapper<RecruitmentApplication> queryWrapper = 
                new LambdaQueryWrapper<RecruitmentApplication>()
                .eq(RecruitmentApplication::getRecruitmentId, recruitmentId);
        
        List<RecruitmentApplication> applications = 
                recruitmentApplicationMapper.selectList(queryWrapper);
        
        long total = applications.size();
        long accepted = applications.stream()
                .filter(app -> Constants.RECRUITMENT_APPLICATION_ACCEPTED.equals(app.getStatus()))
                .count();
        long rejected = applications.stream()
                .filter(app -> Constants.RECRUITMENT_APPLICATION_REJECTED.equals(app.getStatus()))
                .count();
        long pending = applications.stream()
                .filter(app -> Constants.RECRUITMENT_APPLICATION_PENDING.equals(app.getStatus()))
                .count();
        
        return RecruitmentStats.builder()
                .recruitmentId(recruitmentId)
                .totalApplications((int) total)
                .acceptedApplications((int) accepted)
                .rejectedApplications((int) rejected)
                .pendingApplications((int) pending)
                .build();
    }
}
