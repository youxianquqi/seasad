package com.solo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.solo.entity.ClubMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ClubMemberMapper extends BaseMapper<ClubMember> {
    @Select("SELECT * FROM club_member WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<ClubMember> findByUserId(Long userId);
}
