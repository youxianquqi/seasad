package com.solo.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.solo.common.BusinessException;
import com.solo.entity.Tag;
import com.solo.entity.TagRelation;
import com.solo.mapper.TagMapper;
import com.solo.mapper.TagRelationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagMapper tagMapper;
    private final TagRelationMapper tagRelationMapper;

    public List<Tag> listAll() {
        return tagMapper.selectList(new QueryWrapper<Tag>().orderByDesc("usage_count"));
    }

    public List<Tag> listByCategory(String category) {
        QueryWrapper<Tag> qw = new QueryWrapper<Tag>().eq("category", category).orderByDesc("usage_count");
        return tagMapper.selectList(qw);
    }

    public List<Tag> getTagsForTarget(String targetType, Long targetId) {
        List<TagRelation> relations = tagRelationMapper.selectList(
                new QueryWrapper<TagRelation>()
                        .eq("target_type", targetType)
                        .eq("target_id", targetId)
        );
        if (relations.isEmpty()) return List.of();
        List<Long> tagIds = relations.stream().map(TagRelation::getTagId).collect(Collectors.toList());
        return tagMapper.selectBatchIds(tagIds);
    }

    @Transactional
    public void addTagsToTarget(String targetType, Long targetId, List<String> tagNames) {
        for (String name : tagNames) {
            Tag tag = tagMapper.selectOne(new QueryWrapper<Tag>().eq("name", name).last("LIMIT 1"));
            if (tag == null) {
                tag = Tag.builder()
                        .name(name)
                        .category(targetType)
                        .usageCount(1)
                        .createdAt(LocalDateTime.now())
                        .build();
                tagMapper.insert(tag);
            } else {
                tag.setUsageCount(tag.getUsageCount() + 1);
                tagMapper.updateById(tag);
            }

            TagRelation existing = tagRelationMapper.selectOne(
                    new QueryWrapper<TagRelation>()
                            .eq("tag_id", tag.getId())
                            .eq("target_type", targetType)
                            .eq("target_id", targetId)
                            .last("LIMIT 1")
            );
            if (existing == null) {
                tagRelationMapper.insert(TagRelation.builder()
                        .tagId(tag.getId())
                        .targetType(targetType)
                        .targetId(targetId)
                        .build());
            }
        }
    }

    @Transactional
    public void removeTagsFromTarget(String targetType, Long targetId, List<String> tagNames) {
        for (String name : tagNames) {
            Tag tag = tagMapper.selectOne(new QueryWrapper<Tag>().eq("name", name).last("LIMIT 1"));
            if (tag != null) {
                tagRelationMapper.delete(
                        new QueryWrapper<TagRelation>()
                                .eq("tag_id", tag.getId())
                                .eq("target_type", targetType)
                                .eq("target_id", targetId)
                );
                if (tag.getUsageCount() != null && tag.getUsageCount() > 1) {
                    tag.setUsageCount(tag.getUsageCount() - 1);
                    tagMapper.updateById(tag);
                } else {
                    tagMapper.deleteById(tag.getId());
                }
            }
        }
    }

    public List<Long> getTargetIdsByTag(String targetType, List<String> tagNames) {
        List<Tag> tags = tagMapper.selectList(new QueryWrapper<Tag>().in("name", tagNames));
        if (tags.isEmpty()) return List.of();
        List<Long> tagIds = tags.stream().map(Tag::getId).collect(Collectors.toList());
        List<TagRelation> relations = tagRelationMapper.selectList(
                new QueryWrapper<TagRelation>()
                        .eq("target_type", targetType)
                        .in("tag_id", tagIds)
        );
        return relations.stream().map(TagRelation::getTargetId).distinct().collect(Collectors.toList());
    }
}
