package com.techblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techblog.config.BizException;
import com.techblog.entity.BlogArticle;
import com.techblog.entity.BlogArticleFavorite;
import com.techblog.entity.SysUser;
import com.techblog.mapper.BlogArticleFavoriteMapper;
import com.techblog.mapper.BlogArticleMapper;
import com.techblog.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final BlogArticleFavoriteMapper favoriteMapper;
    private final BlogArticleMapper articleMapper;
    private final SysUserMapper userMapper;

    /**
     * 收藏文章
     * @param userId 用户ID
     * @param articleId 文章ID
     * @return 是否成功收藏（已收藏返回false表示幂等）
     */
    @Transactional
    public boolean favoriteArticle(Long userId, Long articleId) {
        // 检查文章是否存在且已发布
        BlogArticle article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BizException("文章不存在");
        }
        if (article.getStatus() != 1) {
            throw new BizException("文章未发布，无法收藏");
        }

        // 检查是否已收藏（幂等性检查）
        int existingCount = favoriteMapper.countByUserIdAndArticleId(userId, articleId);
        if (existingCount > 0) {
            log.info("User {} already favorited article {}, skipping", userId, articleId);
            return false;
        }

        // 创建收藏记录
        BlogArticleFavorite favorite = new BlogArticleFavorite();
        favorite.setUserId(userId);
        favorite.setArticleId(articleId);
        favoriteMapper.insert(favorite);

        // 更新文章收藏数
        article.setFavoriteCount(article.getFavoriteCount() == null ? 1 : article.getFavoriteCount() + 1);
        articleMapper.updateById(article);

        log.info("User {} favorited article {}", userId, articleId);
        return true;
    }

    /**
     * 取消收藏文章
     * @param userId 用户ID
     * @param articleId 文章ID
     * @return 是否成功取消收藏（未收藏返回false）
     */
    @Transactional
    public boolean unfavoriteArticle(Long userId, Long articleId) {
        // 检查文章是否存在
        BlogArticle article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BizException("文章不存在");
        }

        // 检查是否已收藏
        int existingCount = favoriteMapper.countByUserIdAndArticleId(userId, articleId);
        if (existingCount == 0) {
            log.info("User {} has not favorited article {}, skipping", userId, articleId);
            return false;
        }

        // 删除收藏记录
        LambdaQueryWrapper<BlogArticleFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BlogArticleFavorite::getUserId, userId)
               .eq(BlogArticleFavorite::getArticleId, articleId);
        favoriteMapper.delete(wrapper);

        // 更新文章收藏数
        int currentCount = article.getFavoriteCount() == null ? 0 : article.getFavoriteCount();
        article.setFavoriteCount(Math.max(0, currentCount - 1));
        articleMapper.updateById(article);

        log.info("User {} unfavorited article {}", userId, articleId);
        return true;
    }

    /**
     * 检查用户是否已收藏文章
     * @param userId 用户ID
     * @param articleId 文章ID
     * @return 是否已收藏
     */
    public boolean isFavorited(Long userId, Long articleId) {
        if (userId == null) {
            return false;
        }
        return favoriteMapper.countByUserIdAndArticleId(userId, articleId) > 0;
    }

    /**
     * 获取文章的收藏数
     * @param articleId 文章ID
     * @return 收藏数
     */
    public int getFavoriteCount(Long articleId) {
        return favoriteMapper.countByArticleId(articleId);
    }

    /**
     * 获取用户的收藏列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 分页结果
     */
    public Map<String, Object> getUserFavorites(Long userId, int page, int size) {
        Page<BlogArticleFavorite> p = new Page<>(page, size);
        LambdaQueryWrapper<BlogArticleFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BlogArticleFavorite::getUserId, userId)
               .orderByDesc(BlogArticleFavorite::getCreatedAt);
        favoriteMapper.selectPage(p, wrapper);

        // 获取文章详情
        List<Map<String, Object>> records = p.getRecords().stream()
            .map(favorite -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", favorite.getId());
                map.put("articleId", favorite.getArticleId());
                map.put("createdAt", favorite.getCreatedAt());

                // 查询文章信息
                BlogArticle article = articleMapper.selectById(favorite.getArticleId());
                if (article != null) {
                    map.put("title", article.getTitle());
                    map.put("summary", article.getSummary());
                    map.put("coverImage", article.getCoverImage());
                    map.put("viewCount", article.getViewCount());
                    map.put("favoriteCount", article.getFavoriteCount());
                    map.put("createdAt", article.getCreatedAt());

                    // 查询作者信息
                    SysUser author = userMapper.selectById(article.getAuthorId());
                    if (author != null) {
                        map.put("authorName", author.getNickname());
                        map.put("authorAvatar", author.getAvatar());
                    }
                }
                return map;
            })
            .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", p.getTotal());
        result.put("page", page);
        result.put("size", size);
        return result;
    }
}
