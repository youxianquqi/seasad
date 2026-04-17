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
@TableName("report_record")
public class ReportRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reporterId;          // 举报人ID
    private String targetType;        // user, club, article, recruitment, message
    private Long targetId;            // 被举报对象ID
    private String reasonType;        // 举报原因类型：spam, illegal, abuse, etc
    private String content;           // 举报描述
    private String processStatus;     // pending, processed
    private Long processorId;         // 处理人ID
    private LocalDateTime processedAt; // 处理时间
    private String resultNote;        // 处理结果备注
    private LocalDateTime createdAt;
}
