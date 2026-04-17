package com.solo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.solo.common.BusinessException;
import com.solo.common.Constants;
import com.solo.entity.Club;
import com.solo.entity.ClubCertificationRecord;
import com.solo.mapper.ClubCertificationRecordMapper;
import com.solo.mapper.ClubMapper;
import com.solo.service.ClubCertificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ClubCertificationServiceImpl extends ServiceImpl<ClubCertificationRecordMapper, ClubCertificationRecord> 
        implements ClubCertificationService {

    private final ClubCertificationRecordMapper mapper;
    private final ClubMapper clubMapper;
    private final ObjectMapper objectMapper;

    @Override
    public void submitCertification(Long clubId, Long userId, Map<String, Object> materials) {
        Club club = clubMapper.selectById(clubId);
        if (club == null) {
            throw new BusinessException(404, "Club not found");
        }

        // 验证权限：只有社团管理员可以提交
        if (!club.getOwnerId().equals(userId)) {
            throw new BusinessException(403, "Only club owner can submit certification");
        }

        // 检查是否已有待审核的申请
        LambdaQueryWrapper<ClubCertificationRecord> queryWrapper = 
                new LambdaQueryWrapper<ClubCertificationRecord>()
                        .eq(ClubCertificationRecord::getClubId, clubId)
                        .eq(ClubCertificationRecord::getStatus, Constants.CERT_STATUS_PENDING);

        long count = mapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException(400, "Certification request is already pending");
        }

        try {
            String materialsJson = objectMapper.writeValueAsString(materials);
            ClubCertificationRecord record = ClubCertificationRecord.builder()
                    .clubId(clubId)
                    .materialsJson(materialsJson)
                    .status(Constants.CERT_STATUS_PENDING)
                    .createdAt(LocalDateTime.now())
                    .build();

            mapper.insert(record);
        } catch (Exception e) {
            throw new BusinessException("Failed to submit certification: " + e.getMessage());
        }
    }

    @Override
    public ClubCertificationRecord getCertificationRecord(Long clubId) {
        LambdaQueryWrapper<ClubCertificationRecord> queryWrapper =
                new LambdaQueryWrapper<ClubCertificationRecord>()
                        .eq(ClubCertificationRecord::getClubId, clubId)
                        .orderByDesc(ClubCertificationRecord::getCreatedAt)
                        .last("LIMIT 1");

        return mapper.selectOne(queryWrapper);
    }

    @Override
    public IPage<ClubCertificationRecord> pagePendingCertifications(int page, int size) {
        LambdaQueryWrapper<ClubCertificationRecord> queryWrapper =
                new LambdaQueryWrapper<ClubCertificationRecord>()
                        .eq(ClubCertificationRecord::getStatus, Constants.CERT_STATUS_PENDING)
                        .orderByAsc(ClubCertificationRecord::getCreatedAt);

        return mapper.selectPage(new Page<>(page, size), queryWrapper);
    }

    @Override
    public void reviewCertification(Long clubId, String status, Long reviewerId, String remark) {
        // 验证状态值
        if (!Constants.CERT_STATUS_APPROVED.equals(status) && !Constants.CERT_STATUS_REJECTED.equals(status)) {
            throw new BusinessException(400, "Invalid certification status");
        }

        ClubCertificationRecord record = getCertificationRecord(clubId);
        if (record == null) {
            throw new BusinessException(404, "Certification record not found");
        }

        if (!Constants.CERT_STATUS_PENDING.equals(record.getStatus())) {
            throw new BusinessException(400, "Certification has already been reviewed");
        }

        // 更新认证记录
        record.setStatus(status);
        record.setReviewerId(reviewerId);
        record.setReviewedAt(LocalDateTime.now());
        record.setRemark(remark);
        mapper.updateById(record);

        // 同步更新社团认证状态
        Club club = clubMapper.selectById(clubId);
        if (club != null) {
            club.setCertStatus(status);
            club.setUpdatedAt(LocalDateTime.now());
            clubMapper.updateById(club);
        }
    }
}
