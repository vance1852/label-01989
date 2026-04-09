package com.techblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techblog.config.BizException;
import com.techblog.entity.BlogArticle;
import com.techblog.entity.BlogArticleFavorite;
import com.techblog.mapper.BlogArticleFavoriteMapper;
import com.techblog.mapper.BlogArticleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final BlogArticleFavoriteMapper favoriteMapper;
    private final BlogArticleMapper articleMapper;

    @Transactional
    public void favorite(Long articleId, Long userId) {
        if (userId == null) {
            throw new BizException(401, "请先登录");
        }
        BlogArticle article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BizException("文章不存在");
        }
        if (article.getStatus() != 1) {
            throw new BizException("该文章未发布");
        }
        try {
            BlogArticleFavorite favorite = new BlogArticleFavorite();
            favorite.setArticleId(articleId);
            favorite.setUserId(userId);
            favoriteMapper.insert(favorite);
            article.setFavoriteCount(article.getFavoriteCount() == null ? 1 : article.getFavoriteCount() + 1);
            articleMapper.updateById(article);
            log.info("User {} favorited article {}", userId, articleId);
        } catch (DuplicateKeyException e) {
            log.info("User {} already favorited article {} - idempotent", userId, articleId);
        }
    }

    @Transactional
    public void unfavorite(Long articleId, Long userId) {
        if (userId == null) {
            throw new BizException(401, "请先登录");
        }
        BlogArticle article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BizException("文章不存在");
        }
        LambdaQueryWrapper<BlogArticleFavorite> qw = new LambdaQueryWrapper<>();
        qw.eq(BlogArticleFavorite::getArticleId, articleId)
          .eq(BlogArticleFavorite::getUserId, userId);
        int deleted = favoriteMapper.delete(qw);
        if (deleted > 0) {
            int count = Math.max(0, (article.getFavoriteCount() == null ? 0 : article.getFavoriteCount()) - 1);
            article.setFavoriteCount(count);
            articleMapper.updateById(article);
            log.info("User {} unfavorited article {}", userId, articleId);
        } else {
            log.info("User {} trying to unfavorite non-favorited article {} - idempotent", userId, articleId);
        }
    }

    public boolean isFavorited(Long articleId, Long userId) {
        if (userId == null) return false;
        LambdaQueryWrapper<BlogArticleFavorite> qw = new LambdaQueryWrapper<>();
        qw.eq(BlogArticleFavorite::getArticleId, articleId)
          .eq(BlogArticleFavorite::getUserId, userId);
        return favoriteMapper.selectCount(qw) > 0;
    }

    public Map<String, Object> getUserFavorites(int page, int size, Long userId) {
        if (userId == null) {
            throw new BizException(401, "请先登录");
        }
        Page<BlogArticle> p = new Page<>(page, size);
        LambdaQueryWrapper<BlogArticle> qw = new LambdaQueryWrapper<>();
        qw.eq(BlogArticle::getStatus, 1)
          .orderByDesc(BlogArticle::getCreatedAt);
        favoriteMapper.selectUserFavoriteArticles(p, qw, userId);
        Map<String, Object> result = new HashMap<>();
        result.put("records", p.getRecords());
        result.put("total", p.getTotal());
        result.put("page", page);
        result.put("size", size);
        return result;
    }
}