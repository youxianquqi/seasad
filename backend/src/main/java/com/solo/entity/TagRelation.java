package com.solo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tag_relation")
public class TagRelation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tagId;
    private String targetType;
    private Long targetId;
}
