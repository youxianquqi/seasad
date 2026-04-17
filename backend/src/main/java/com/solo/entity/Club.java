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
@TableName("club")
public class Club {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String school;
    private String description;
    private String avatar;
    private Long ownerId;
    private String certStatus; // pending, approved, rejected
    private Integer memberCount;
    private Integer activityScore;
    private String visibility; // public, private
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
