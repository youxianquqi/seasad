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
@TableName("conversation")
public class Conversation {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long user1Id;
    private Long user2Id;
    private String sceneType; // recruitment, club_cooperation, activity_cooperation
    private Long sceneId; // recruitmentId, clubId, activityId
    private LocalDateTime lastMessageAt;
    private LocalDateTime createdAt;
}
