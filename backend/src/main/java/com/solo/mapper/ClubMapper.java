package com.solo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.solo.entity.Club;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ClubMapper extends BaseMapper<Club> {
    @Select({
            "<script>",
            "SELECT * FROM club",
            "<where>",
            "<if test='school != null and school != \"\"'> school = #{school} </if>",
            "<if test='name != null and name != \"\"'>",
            "AND name LIKE CONCAT('%', #{name}, '%')",
            "</if>",
            "</where>",
            "ORDER BY created_at DESC",
            "</script>"
    })
    List<Club> searchBySchoolAndName(@Param("school") String school, @Param("name") String name);
}
