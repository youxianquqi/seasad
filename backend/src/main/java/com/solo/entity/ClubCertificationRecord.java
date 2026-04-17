package com.solo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("club_certification_record")
public class ClubCertificationRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long clubId;
    private String materialsJson;    // 申请材料，存储为JSON
    private String status;           // pending, approved, rejected
    private Long reviewerId;         // 审核人ID
    private LocalDateTime reviewedAt; // 审核时间
    private String remark;           // 审核备注
    private LocalDateTime createdAt;
}
