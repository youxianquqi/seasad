package com.solo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RankingRuleResponse {
    private String title;
    private String description;
    private List<RankingDimension> dimensions;
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RankingDimension {
        private String name;
        private String description;
        private Integer weight;
        private Integer maxScore;
    }
}
