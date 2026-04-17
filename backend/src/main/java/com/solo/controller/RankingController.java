package com.solo.controller;

import com.solo.common.ApiResponse;
import com.solo.dto.RankingRuleResponse;
import com.solo.entity.Club;
import com.solo.entity.RankingSnapshot;
import com.solo.mapper.ClubMapper;
import com.solo.service.RankingService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/rankings")
@RequiredArgsConstructor
public class RankingController {

    private final ClubMapper clubMapper;
    private final RankingService rankingService;
    private final ObjectMapper objectMapper;

    @GetMapping
    public ApiResponse<?> listRankings(@RequestParam(required = false) String period) {
        List<Club> clubs = clubMapper.selectList(null)
                .stream()
                .sorted((a, b) -> Integer.compare(
                        b.getActivityScore() == null ? 0 : b.getActivityScore(),
                        a.getActivityScore() == null ? 0 : a.getActivityScore()))
                .limit(50)
                .toList();
        return ApiResponse.success(clubs, "Rankings");
    }

    @GetMapping("/{id}")
    public ApiResponse<?> getRankingDetail(@PathVariable Long id) {
        Club club = clubMapper.selectById(id);
        if (club == null) {
            return ApiResponse.error(404, "Club not found");
        }
        return ApiResponse.success(club);
    }

    @GetMapping("/rules")
    public ApiResponse<?> getRankingRules() {
        RankingRuleResponse rules = buildRankingRules();
        return ApiResponse.success(rules);
    }
    
    @GetMapping("/history")
    public ApiResponse<?> getHistoryRanking(@RequestParam String period) {
        try {
            RankingSnapshot snapshot = rankingService.getHistoryRanking(period);
            // 反序列化 JSON
            List<Club> clubs = objectMapper.readValue(
                    snapshot.getRankingData(),
                    new TypeReference<List<Club>>() {}
            );
            return ApiResponse.success(clubs, "History ranking for period: " + period);
        } catch (Exception e) {
            return ApiResponse.error(500, "Failed to parse ranking data");
        }
    }
    
    @GetMapping("/history/periods")
    public ApiResponse<?> listAvailablePeriods() {
        List<String> periods = rankingService.listAvailablePeriods();
        return ApiResponse.success(periods, "Available periods");
    }

    private RankingRuleResponse buildRankingRules() {
        List<RankingRuleResponse.RankingDimension> dimensions = Arrays.asList(
                RankingRuleResponse.RankingDimension.builder()
                        .name("活动热度")
                        .description("根据社团发布活动数量和参与度计算")
                        .weight(40)
                        .maxScore(100)
                        .build(),
                RankingRuleResponse.RankingDimension.builder()
                        .name("成员规模")
                        .description("社团成员数量越多，排名越靠前")
                        .weight(30)
                        .maxScore(100)
                        .build(),
                RankingRuleResponse.RankingDimension.builder()
                        .name("认证状态")
                        .description("通过官方认证的社团获得加分")
                        .weight(20)
                        .maxScore(100)
                        .build(),
                RankingRuleResponse.RankingDimension.builder()
                        .name("内容质量")
                        .description("知识库文章数和点赞评论情况")
                        .weight(10)
                        .maxScore(100)
                        .build()
        );

        return RankingRuleResponse.builder()
                .title("社团排行榜规则")
                .description("综合多个维度计算社团排名，每周更新一次")
                .dimensions(dimensions)
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
