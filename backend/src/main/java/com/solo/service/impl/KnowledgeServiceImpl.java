package com.solo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.solo.common.BusinessException;
import com.solo.common.Constants;
import com.solo.entity.ClubMember;
import com.solo.entity.KnowledgeArticle;
import com.solo.mapper.ClubMemberMapper;
import com.solo.mapper.KnowledgeArticleMapper;
import com.solo.service.KnowledgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgeServiceImpl extends ServiceImpl<KnowledgeArticleMapper, KnowledgeArticle> implements KnowledgeService {

    private final ClubMemberMapper clubMemberMapper;

    @Override
    public List<KnowledgeArticle> listArticles(Long clubId) {
        var query = lambdaQuery().eq(KnowledgeArticle::getVisibility, Constants.VISIBILITY_PUBLIC);
        if (clubId != null) {
            query.eq(KnowledgeArticle::getClubId, clubId);
        }
        return query.orderByDesc(KnowledgeArticle::getCreatedAt).list();
    }

    @Override
    public KnowledgeArticle createArticle(KnowledgeArticle article, Long authorId) {
        if (article.getClubId() == null) {
            throw new BusinessException("clubId is required");
        }
        if (article.getTitle() == null || article.getTitle().isBlank()) {
            throw new BusinessException("title is required");
        }
        ClubMember membership = clubMemberMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ClubMember>()
                        .eq("club_id", article.getClubId())
                        .eq("user_id", authorId)
        );
        if (membership == null) {
            throw new BusinessException(403, "Only club members can publish articles");
        }
        article.setAuthorId(authorId);
        if (article.getVisibility() == null) {
            article.setVisibility(Constants.VISIBILITY_PUBLIC);
        } else if (!Constants.VISIBILITY_PUBLIC.equals(article.getVisibility())
                && !Constants.VISIBILITY_PRIVATE.equals(article.getVisibility())) {
            throw new BusinessException("Unsupported visibility");
        }
        if (article.getAuditStatus() == null) {
            article.setAuditStatus(Constants.AUDIT_STATUS_DRAFT);
        }
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setPublishedAt(LocalDateTime.now());
        article.setCreatedAt(LocalDateTime.now());
        article.setUpdatedAt(LocalDateTime.now());
        save(article);
        return article;
    }

    @Override
    public KnowledgeArticle updateArticle(Long id, KnowledgeArticle article, Long userId) {
        KnowledgeArticle existing = getById(id);
        if (existing == null) {
            throw new BusinessException(404, "Article not found");
        }
        if (!userId.equals(existing.getAuthorId())) {
            throw new BusinessException(403, "No permission to update this article");
        }
        if (article.getTitle() != null && article.getTitle().isBlank()) {
            throw new BusinessException("title cannot be blank");
        }
        if (article.getTitle() != null) {
            existing.setTitle(article.getTitle());
        }
        if (article.getContent() != null) {
            existing.setContent(article.getContent());
        }
        if (article.getVisibility() != null) {
            if (!Constants.VISIBILITY_PUBLIC.equals(article.getVisibility())
                    && !Constants.VISIBILITY_PRIVATE.equals(article.getVisibility())) {
                throw new BusinessException("Unsupported visibility");
            }
            existing.setVisibility(article.getVisibility());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        updateById(existing);
        return existing;
    }

    @Override
    public void deleteArticle(Long id, Long userId) {
        KnowledgeArticle existing = getById(id);
        if (existing == null) {
            return;
        }
        if (!userId.equals(existing.getAuthorId())) {
            throw new BusinessException(403, "No permission to delete this article");
        }
        removeById(id);
    }
}
