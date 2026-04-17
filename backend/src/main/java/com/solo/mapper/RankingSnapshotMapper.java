package com.solo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.solo.entity.RankingSnapshot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RankingSnapshotMapper extends BaseMapper<RankingSnapshot> {
    
    @Select("SELECT * FROM ranking_snapshot WHERE period = #{period}")
    RankingSnapshot selectByPeriod(@Param("period") String period);
    
    @Select("SELECT * FROM ranking_snapshot ORDER BY created_at DESC LIMIT 20")
    List<RankingSnapshot> selectRecent();
}
