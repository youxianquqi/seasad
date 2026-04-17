package com.solo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecruitmentStats {
    private Long recruitmentId;
    
    /**
     * 总投递数
     */
    private Integer totalApplications;
    
    /**
     * 已通过数
     */
    private Integer acceptedApplications;
    
    /**
     * 已拒绝数
     */
    private Integer rejectedApplications;
    
    /**
     * 待审核数
     */
    private Integer pendingApplications;
    
    /**
     * 计算通过率
     */
    public Integer getAcceptanceRate() {
        if (totalApplications == null || totalApplications == 0) {
            return 0;
        }
        return (acceptedApplications * 100) / totalApplications;
    }
}
