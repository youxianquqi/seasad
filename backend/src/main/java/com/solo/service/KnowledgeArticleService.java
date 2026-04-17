package com.solo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.solo.entity.KnowledgeArticle;
import com.solo.vo.KnowledgeArticleDetail;

public interface KnowledgeArticleService extends IService<KnowledgeArticle> {
    
    /**
     * 发布文章
     * @param article 文章对象
     * @param userId 发布者 ID
     */
    KnowledgeArticle publishArticle(KnowledgeArticle article, Long userId);
    
    /**
     * 获取文章详情（包含阅读数等元数据）
     * @param id 文章 ID
     */
    KnowledgeArticleDetail getArticleDetail(Long id);
    
    /**
     * 编辑文章（仅作者可编辑）
     * @param id 文章 ID
     * @param article 更新内容
     * @param userId 当前用户 ID
     */
    void updateArticle(Long id, KnowledgeArticle article, Long userId);
    
    /**
     * 删除文章（仅作者可删除）
     * @param id 文章 ID
     * @param userId 当前用户 ID
     */
    void deleteArticle(Long id, Long userId);
    
    /**
     * 获取用户发布的所有文章
     * @param userId 用户 ID
     * @param page 页码
     * @param size 每页大小
     */
    IPage<KnowledgeArticle> getUserArticles(Long userId, int page, int size);
    
    /**
     * 增加阅读数
     * @param id 文章 ID
     */
    void incrementViewCount(Long id);
}
