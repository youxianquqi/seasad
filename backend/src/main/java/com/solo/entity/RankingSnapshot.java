package com.solo.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ranking_snapshot")
public class RankingSnapshot {
    @TableId
    private Long id;
    
    /**
     * 期次标识，如 "2026-04-week1", "2026-04-month"
     */
    private String period;
    
    /**
     * 完整排行数据的 JSON 格式
     */
    private String rankingData;
    
    /**
     * 快照时间
     */
    private LocalDateTime snapshotDate;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
