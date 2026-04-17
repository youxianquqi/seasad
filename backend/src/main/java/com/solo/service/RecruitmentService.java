package com.solo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.solo.entity.Recruitment;
import com.solo.entity.RecruitmentApplication;
import com.solo.vo.RecruitmentStats;

import java.util.List;
import java.util.Map;

public interface RecruitmentService extends IService<Recruitment> {
    Recruitment createRecruitment(Recruitment recruitment, Long publisherId, String publisherType);
    List<Recruitment> listRecruitments(String type);
    Recruitment detail(Long id);
    void apply(Long recruitmentId, Long applicantId, Map<String, Object> application);
    List<Recruitment> pendingAudit();
    void updateAuditStatus(Long id, String auditStatus);

    // 招募状态流转相关接口
    void closeRecruitment(Long recruitmentId, Long userId);
    void reopenRecruitment(Long recruitmentId, Long userId);
    IPage<RecruitmentApplication> listApplications(Long recruitmentId, int page, int size);
    void reviewApplication(Long applicationId, String status, Long userId);
    
    /**
     * 获取我发布的招募列表（分页）
     * @param publisherId 发布者 ID
     * @param page 页码
     * @param size 每页大小
     */
    IPage<Recruitment> getMyRecruitments(Long publisherId, int page, int size);
    
    /**
     * 获取招募的统计数据
     * @param recruitmentId 招募 ID
     * @return 包含投递数、通过数、拒绝数的统计对象
     */
    RecruitmentStats getRecruitmentStats(Long recruitmentId);
}
