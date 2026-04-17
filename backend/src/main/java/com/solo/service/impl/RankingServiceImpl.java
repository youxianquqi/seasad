package com.solo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.solo.common.BusinessException;
import com.solo.entity.Club;
import com.solo.entity.RankingSnapshot;
import com.solo.mapper.ClubMapper;
import com.solo.mapper.RankingSnapshotMapper;
import com.solo.service.RankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RankingServiceImpl extends ServiceImpl<ClubMapper, Club> implements RankingService {
    
    private final RankingSnapshotMapper rankingSnapshotMapper;
    private final ObjectMapper objectMapper;
    
    @Override
    public RankingSnapshot getHistoryRanking(String period) {
        RankingSnapshot snapshot = rankingSnapshotMapper.selectByPeriod(period);
        if (snapshot == null) {
            throw new BusinessException(404, "History ranking not found for period: " + period);
        }
        return snapshot;
    }
    
    @Override
    public List<String> listAvailablePeriods() {
        return rankingSnapshotMapper.selectRecent()
                .stream()
                .map(RankingSnapshot::getPeriod)
                .distinct()
                .collect(Collectors.toList());
    }
    
    @Override
    public void saveSnapshot(String period) {
        try {
            // 获取当前排行榜数据
            List<Club> clubs = baseMapper.selectList(null)
                    .stream()
                    .sorted((a, b) -> Integer.compare(
                            b.getActivityScore() == null ? 0 : b.getActivityScore(),
                            a.getActivityScore() == null ? 0 : a.getActivityScore()))
                    .collect(Collectors.toList());
            
            // 转为 JSON
            String rankingJson = objectMapper.writeValueAsString(clubs);
            
            // 保存快照
            RankingSnapshot snapshot = RankingSnapshot.builder()
                    .period(period)
                    .rankingData(rankingJson)
                    .snapshotDate(LocalDateTime.now())
                    .build();
            
            rankingSnapshotMapper.insert(snapshot);
        } catch (JsonProcessingException e) {
            throw new BusinessException("Failed to save ranking snapshot: " + e.getMessage());
        }
    }
}
