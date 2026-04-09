package com.techblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.techblog.config.BizException;
import com.techblog.entity.BlogArticle;
import com.techblog.entity.BlogFavorite;
import com.techblog.mapper.BlogArticleMapper;
import com.techblog.mapper.BlogFavoriteMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final BlogFavoriteMapper favoriteMapper;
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
            throw new BizException("文章未发布，无法收藏");
        }
        
        BlogFavorite favorite = new BlogFavorite();
        favorite.setArticleId(articleId);
        favorite.setUserId(userId);
        
        try {
            favoriteMapper.insert(favorite);
            log.info("User {} favored article {}", userId, articleId);
        } catch (DuplicateKeyException e) {
            log.info("User {} already favored article {}, idempotent", userId, articleId);
        }
    }

    @Transactional
    public void unfavorite(Long articleId, Long userId) {
        if (userId == null) {
            throw new BizException(401, "请先登录");
        }
        int deleted = favoriteMapper.delete(
                new LambdaQueryWrapper<BlogFavorite>()
                        .eq(BlogFavorite::getArticleId, articleId)
                        .eq(BlogFavorite::getUserId, userId)
        );
        if (deleted > 0) {
            log.info("User {} unfavored article {}", userId, articleId);
        }
    }

    public boolean isFavored(Long articleId, Long userId) {
        if (userId == null) {
            return false;
        }
        BlogFavorite favorite = favoriteMapper.selectOne(
                new LambdaQueryWrapper<BlogFavorite>()
                        .eq(BlogFavorite::getArticleId, articleId)
                        .eq(BlogFavorite::getUserId, userId)
        );
        return favorite != null;
    }

    public int getFavoriteCount(Long articleId) {
        return favoriteMapper.countByArticleId(articleId);
    }

    public Map<String, Object> getUserFavorites(Long userId, int page, int size) {
        if (userId == null) {
            throw new BizException(401, "请先登录");
        }
        int offset = (page - 1) * size;
        List<Map<String, Object>> records = favoriteMapper.selectUserFavoritesWithArticleInfo(userId, offset, size);
        int total = favoriteMapper.countUserFavorites(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        return result;
    }
}