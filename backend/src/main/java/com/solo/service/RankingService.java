package com.solo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.solo.entity.Club;
import com.solo.entity.RankingSnapshot;

import java.util.List;

public interface RankingService extends IService<Club> {
    
    /**
     * 获取历史排行榜
     * @param period 期次，如 "2026-04-week1", "2026-04-month"
     * @return 该期次的排行数据
     */
    RankingSnapshot getHistoryRanking(String period);
    
    /**
     * 获取所有可用的期次列表
     */
    List<String> listAvailablePeriods();
    
    /**
     * 保存当前排行榜快照（管理员定期调用）
     * @param period 期次标识
     */
    void saveSnapshot(String period);
}
