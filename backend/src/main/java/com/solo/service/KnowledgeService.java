package com.solo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.solo.entity.KnowledgeArticle;

import java.util.List;

public interface KnowledgeService extends IService<KnowledgeArticle> {
    List<KnowledgeArticle> listArticles(Long clubId);
    KnowledgeArticle createArticle(KnowledgeArticle article, Long authorId);
    KnowledgeArticle updateArticle(Long id, KnowledgeArticle article, Long userId);
    void deleteArticle(Long id, Long userId);
}
