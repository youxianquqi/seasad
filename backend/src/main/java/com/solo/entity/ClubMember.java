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
@TableName("club_member")
public class ClubMember {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long clubId;
    private Long userId;
    private String role;
    private LocalDateTime createdAt;
}
