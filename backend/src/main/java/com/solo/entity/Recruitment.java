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
@TableName("recruitment")
public class Recruitment {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long publisherId;
    private String publisherType; // student, organization
    private String type; // internship, recruitment, task, cooperation
    private String title;
    private String description;
    private String location;
    private LocalDateTime deadline;
    private String salary;
    private String status; // draft, published, closed, cancelled
    private String auditStatus; // pending, approved, rejected
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
