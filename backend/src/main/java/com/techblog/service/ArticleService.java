package com.techblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techblog.config.BizException;
import com.techblog.dto.ArticleRequest;
import com.techblog.entity.BlogArticle;
import com.techblog.entity.BlogArticleTag;
import com.techblog.entity.BlogComment;
import com.techblog.entity.SysUser;
import com.techblog.mapper.BlogArticleMapper;
import com.techblog.mapper.BlogArticleTagMapper;
import com.techblog.mapper.BlogCommentMapper;
import com.techblog.mapper.SysUserMapper;
import com.techblog.mapper.BlogCategoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleService {

    private final BlogArticleMapper articleMapper;
    private final BlogArticleTagMapper articleTagMapper;
    private final BlogCommentMapper commentMapper;
    private final SysUserMapper userMapper;
    private final BlogCategoryMapper categoryMapper;
    private final FavoriteService favoriteService;

    public Map<String, Object> list(int page, int size, Long categoryId, String keyword, Integer status, Long authorId) {
        Page<BlogArticle> p = new Page<>(page, size);
        LambdaQueryWrapper<BlogArticle> qw = new LambdaQueryWrapper<>();
        if (authorId != null) qw.eq(BlogArticle::getAuthorId, authorId);
        if (categoryId != null) qw.eq(BlogArticle::getCategoryId, categoryId);
        if (status != null) qw.eq(BlogArticle::getStatus, status);
        else if (authorId == null) qw.eq(BlogArticle::getStatus, 1); // default: published only (unless viewing own)
        if (keyword != null && !keyword.isBlank()) {
            qw.and(w -> w.like(BlogArticle::getTitle, keyword).or().like(BlogArticle::getSummary, keyword));
        }
        qw.orderByDesc(BlogArticle::getCreatedAt);
        articleMapper.selectPage(p, qw);

        // enrich with author info
        List<Map<String, Object>> records = p.getRecords().stream().map(article -> enrichArticle(article, null)).collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", p.getTotal());
        result.put("page", page);
        result.put("size", size);
        return result;
    }

    public Map<String, Object> getById(Long id) {
        return getById(id, null);
    }

    public Map<String, Object> getById(Long id, Long currentUserId) {
        BlogArticle article = articleMapper.selectById(id);
        if (article == null) throw new BizException("文章不存在");
        // increment view count
        article.setViewCount(article.getViewCount() == null ? 1 : article.getViewCount() + 1);
        articleMapper.updateById(article);
        Map<String, Object> result = enrichArticle(article, currentUserId);
        // get tags
        List<BlogArticleTag> tags = articleTagMapper.selectList(
                new LambdaQueryWrapper<BlogArticleTag>().eq(BlogArticleTag::getArticleId, id));
        result.put("tagIds", tags.stream().map(BlogArticleTag::getTagId).collect(Collectors.toList()));
        return result;
    }

    @Transactional
    public BlogArticle create(ArticleRequest req, Long authorId) {
        BlogArticle article = new BlogArticle();
        article.setAuthorId(authorId);
        article.setCategoryId(req.getCategoryId());
        article.setTitle(req.getTitle());
        article.setSummary(req.getSummary());
        article.setContent(req.getContent());
        article.setCoverImage(req.getCoverImage());
        article.setStatus(req.getStatus());
        article.setViewCount(0);
        articleMapper.insert(article);
        saveTags(article.getId(), req.getTagIds());
        log.info("Article created: {} by user {}", article.getId(), authorId);
        return article;
    }

    @Transactional
    public BlogArticle update(Long id, ArticleRequest req, Long userId, Integer role) {
        BlogArticle article = articleMapper.selectById(id);
        if (article == null) throw new BizException("文章不存在");
        if (!article.getAuthorId().equals(userId) && !Integer.valueOf(1).equals(role)) {
            throw new BizException(403, "无权修改此文章");
        }
        article.setCategoryId(req.getCategoryId());
        article.setTitle(req.getTitle());
        article.setSummary(req.getSummary());
        article.setContent(req.getContent());
        article.setCoverImage(req.getCoverImage());
        article.setStatus(req.getStatus());
        articleMapper.updateById(article);
        saveTags(article.getId(), req.getTagIds());
        log.info("Article updated: {}", id);
        return article;
    }

    public void delete(Long id, Long userId, Integer role) {
        BlogArticle article = articleMapper.selectById(id);
        if (article == null) throw new BizException("文章不存在");
        if (!article.getAuthorId().equals(userId) && !Integer.valueOf(1).equals(role)) {
            throw new BizException(403, "无权删除此文章");
        }
        // delete comments first (foreign key constraint)
        commentMapper.delete(new LambdaQueryWrapper<BlogComment>().eq(BlogComment::getArticleId, id));
        // delete tags (foreign key constraint)
        articleTagMapper.delete(new LambdaQueryWrapper<BlogArticleTag>().eq(BlogArticleTag::getArticleId, id));
        articleMapper.deleteById(id);
        log.info("Article deleted: {}", id);
    }

    private void saveTags(Long articleId, List<Long> tagIds) {
        articleTagMapper.delete(new LambdaQueryWrapper<BlogArticleTag>().eq(BlogArticleTag::getArticleId, articleId));
        if (tagIds != null) {
            tagIds.forEach(tagId -> {
                BlogArticleTag at = new BlogArticleTag();
                at.setArticleId(articleId);
                at.setTagId(tagId);
                articleTagMapper.insert(at);
            });
        }
    }

    private Map<String, Object> enrichArticle(BlogArticle article, Long currentUserId) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", article.getId());
        map.put("title", article.getTitle());
        map.put("summary", article.getSummary());
        map.put("content", article.getContent());
        map.put("coverImage", article.getCoverImage());
        map.put("status", article.getStatus());
        map.put("viewCount", article.getViewCount());
        map.put("favoriteCount", favoriteService.getFavoriteCount(article.getId()));
        if (currentUserId != null) {
            map.put("favored", favoriteService.isFavored(article.getId(), currentUserId));
        }
        map.put("categoryId", article.getCategoryId());
        map.put("authorId", article.getAuthorId());
        map.put("createdAt", article.getCreatedAt());
        map.put("updatedAt", article.getUpdatedAt());
        SysUser author = userMapper.selectById(article.getAuthorId());
        if (author != null) {
            map.put("authorName", author.getNickname());
            map.put("authorAvatar", author.getAvatar());
        }
        return map;
    }
}
