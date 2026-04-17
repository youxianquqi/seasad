package com.solo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.solo.common.BusinessException;
import com.solo.common.Constants;
import com.solo.entity.KnowledgeArticle;
import com.solo.entity.User;
import com.solo.mapper.KnowledgeArticleMapper;
import com.solo.mapper.UserMapper;
import com.solo.service.KnowledgeArticleService;
import com.solo.utils.AuthUtils;
import com.solo.vo.KnowledgeArticleDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class KnowledgeArticleServiceImpl extends ServiceImpl<KnowledgeArticleMapper, KnowledgeArticle> 
        implements KnowledgeArticleService {
    
    private final UserMapper userMapper;
    
    @Override
    public KnowledgeArticle publishArticle(KnowledgeArticle article, Long userId) {
        if (article.getTitle() == null || article.getTitle().isBlank()) {
            throw new BusinessException("Title is required");
        }
        if (article.getContent() == null || article.getContent().isBlank()) {
            throw new BusinessException("Content is required");
        }
        
        article.setAuthorId(userId);
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCreatedAt(LocalDateTime.now());
        article.setUpdatedAt(LocalDateTime.now());
        article.setAuditStatus(Constants.AUDIT_STATUS_PENDING);
        
        baseMapper.insert(article);
        return article;
    }
    
    @Override
    public KnowledgeArticleDetail getArticleDetail(Long id) {
        KnowledgeArticle article = baseMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(404, "Article not found");
        }
        
        User author = userMapper.selectById(article.getAuthorId());
        Long currentUserId = AuthUtils.currentUserId();
        
        return KnowledgeArticleDetail.builder()
                .id(article.getId())
                .title(article.getTitle())
                .content(article.getContent())
                .authorId(article.getAuthorId())
                .authorName(author != null ? author.getNickname() : "Unknown")
                .viewCount(article.getViewCount())
                .likeCount(article.getLikeCount())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .isAuthor(currentUserId != null && currentUserId.equals(article.getAuthorId()))
                .build();
    }
    
    @Override
    public void updateArticle(Long id, KnowledgeArticle article, Long userId) {
        KnowledgeArticle existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "Article not found");
        }
        
        // 仅作者可编辑
        if (!existing.getAuthorId().equals(userId)) {
            throw new BusinessException(403, "Only author can edit this article");
        }
        
        existing.setTitle(article.getTitle() != null ? article.getTitle() : existing.getTitle());
        existing.setContent(article.getContent() != null ? article.getContent() : existing.getContent());
        existing.setUpdatedAt(LocalDateTime.now());
        
        baseMapper.updateById(existing);
    }
    
    @Override
    public void deleteArticle(Long id, Long userId) {
        KnowledgeArticle article = baseMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(404, "Article not found");
        }
        
        // 仅作者可删除
        if (!article.getAuthorId().equals(userId)) {
            throw new BusinessException(403, "Only author can delete this article");
        }
        
        baseMapper.deleteById(id);
    }
    
    @Override
    public IPage<KnowledgeArticle> getUserArticles(Long userId, int page, int size) {
        LambdaQueryWrapper<KnowledgeArticle> queryWrapper = 
                new LambdaQueryWrapper<KnowledgeArticle>()
                .eq(KnowledgeArticle::getAuthorId, userId)
                .orderByDesc(KnowledgeArticle::getCreatedAt);
        
        return baseMapper.selectPage(new Page<>(page, size), queryWrapper);
    }
    
    @Override
    public void incrementViewCount(Long id) {
        KnowledgeArticle article = baseMapper.selectById(id);
        if (article != null) {
            article.setViewCount((article.getViewCount() != null ? article.getViewCount() : 0) + 1);
            baseMapper.updateById(article);
        }
    }
}

