package com.solo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.solo.entity.ClubCertificationRecord;

import java.util.Map;

public interface ClubCertificationService extends IService<ClubCertificationRecord> {
    /**
     * 提交社团认证申请
     */
    void submitCertification(Long clubId, Long userId, Map<String, Object> materials);

    /**
     * 获取社团认证记录
     */
    ClubCertificationRecord getCertificationRecord(Long clubId);

    /**
     * 分页查询待审核的认证申请
     */
    IPage<ClubCertificationRecord> pagePendingCertifications(int page, int size);

    /**
     * 审核社团认证（管理员）
     */
    void reviewCertification(Long clubId, String status, Long reviewerId, String remark);
}
