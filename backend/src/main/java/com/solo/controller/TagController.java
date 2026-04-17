package com.solo.controller;

import com.solo.common.ApiResponse;
import com.solo.entity.Tag;
import com.solo.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public ApiResponse<?> listTags(@RequestParam(required = false) String category) {
        List<Tag> tags = category != null ? tagService.listByCategory(category) : tagService.listAll();
        return ApiResponse.success(tags);
    }

    @GetMapping("/target/{targetType}/{targetId}")
    public ApiResponse<?> getTargetTags(@PathVariable String targetType, @PathVariable Long targetId) {
        List<Tag> tags = tagService.getTagsForTarget(targetType, targetId);
        return ApiResponse.success(tags);
    }

    @PostMapping("/target/{targetType}/{targetId}")
    public ApiResponse<?> addTags(@PathVariable String targetType, @PathVariable Long targetId, @RequestBody Map<String, List<String>> body) {
        tagService.addTagsToTarget(targetType, targetId, body.get("tags"));
        return ApiResponse.success(null, "Tags added");
    }

    @DeleteMapping("/target/{targetType}/{targetId}")
    public ApiResponse<?> removeTags(@PathVariable String targetType, @PathVariable Long targetId, @RequestBody Map<String, List<String>> body) {
        tagService.removeTagsFromTarget(targetType, targetId, body.get("tags"));
        return ApiResponse.success(null, "Tags removed");
    }

    @GetMapping("/search")
    public ApiResponse<?> searchByTags(@RequestParam String targetType, @RequestParam List<String> tags) {
        List<Long> ids = tagService.getTargetIdsByTag(targetType, tags);
        return ApiResponse.success(ids);
    }
}
