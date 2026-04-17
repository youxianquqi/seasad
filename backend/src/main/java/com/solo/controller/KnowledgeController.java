package com.solo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.solo.common.ApiResponse;
import com.solo.common.Constants;
import com.solo.entity.KnowledgeArticle;
import com.solo.service.KnowledgeArticleService;
import com.solo.service.KnowledgeService;
import com.solo.utils.AuthUtils;
import com.solo.vo.KnowledgeArticleDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeService knowledgeService;
    private final KnowledgeArticleService knowledgeArticleService;

    @GetMapping
    public ApiResponse<?> listArticles(@RequestParam(required = false) Long clubId) {
        List<KnowledgeArticle> list = knowledgeService.listArticles(clubId);
        return ApiResponse.success(list);
    }

    @PostMapping
    public ApiResponse<?> createArticle(@RequestBody KnowledgeArticle article) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        return ApiResponse.success(knowledgeService.createArticle(article, userId), "Article created");
    }

    @PutMapping("/{id}")
    public ApiResponse<?> updateArticle(@PathVariable Long id, @RequestBody KnowledgeArticle article) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        return ApiResponse.success(knowledgeService.updateArticle(id, article, userId), "Article updated");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> deleteArticle(@PathVariable Long id) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        knowledgeService.deleteArticle(id, userId);
        return ApiResponse.success(null, "Article deleted");
    }
    
    @GetMapping("/{id}/detail")
    public ApiResponse<?> getArticleDetail(@PathVariable Long id) {
        KnowledgeArticleDetail detail = knowledgeArticleService.getArticleDetail(id);
        // 增加阅读数
        knowledgeArticleService.incrementViewCount(id);
        return ApiResponse.success(detail, "Article detail");
    }
    
    @GetMapping("/user/articles")
    public ApiResponse<?> getUserArticles(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = AuthUtils.currentUserId();
        IPage<KnowledgeArticle> result = knowledgeArticleService.getUserArticles(userId, page, size);
        return ApiResponse.success(result, "User articles");
    }
}
