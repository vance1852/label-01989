package com.techblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techblog.config.BizException;
import com.techblog.entity.BlogArticle;
import com.techblog.entity.BlogComment;
import com.techblog.entity.SysUser;
import com.techblog.mapper.BlogArticleMapper;
import com.techblog.mapper.BlogCommentMapper;
import com.techblog.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

    private final BlogCommentMapper commentMapper;
    private final SysUserMapper userMapper;
    private final BlogArticleMapper articleMapper;

    public Map<String, Object> list(Long articleId, int page, int size, boolean includeHidden) {
        Page<BlogComment> p = new Page<>(page, size);
        LambdaQueryWrapper<BlogComment> qw = new LambdaQueryWrapper<>();
        if (articleId != null) qw.eq(BlogComment::getArticleId, articleId);
        if (!includeHidden) {
            qw.eq(BlogComment::getStatus, 1);
        }
        qw.orderByDesc(BlogComment::getCreatedAt);
        commentMapper.selectPage(p, qw);

        List<Map<String, Object>> records = p.getRecords().stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("content", c.getContent());
            map.put("status", c.getStatus());
            map.put("createdAt", c.getCreatedAt());
            map.put("articleId", c.getArticleId());
            map.put("userId", c.getUserId());
            SysUser user = userMapper.selectById(c.getUserId());
            if (user != null) {
                map.put("nickname", user.getNickname());
                map.put("avatar", user.getAvatar());
            }
            BlogArticle article = articleMapper.selectById(c.getArticleId());
            if (article != null) {
                map.put("articleTitle", article.getTitle());
            }
            return map;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", p.getTotal());
        return result;
    }

    public BlogComment create(Long articleId, String content, Long userId) {
        BlogComment comment = new BlogComment();
        comment.setArticleId(articleId);
        comment.setContent(content);
        comment.setUserId(userId);
        comment.setStatus(1);
        commentMapper.insert(comment);
        log.info("Comment created on article {} by user {}", articleId, userId);
        return comment;
    }

    public void delete(Long id, Long userId, Integer role) {
        BlogComment comment = commentMapper.selectById(id);
        if (comment == null) throw new BizException("评论不存在");
        if (!comment.getUserId().equals(userId) && role != 1) {
            throw new BizException(403, "无权删除此评论");
        }
        commentMapper.deleteById(id);
        log.info("Comment deleted: {}", id);
    }
    public void updateStatus(Long id, Integer status, Integer role) {
        if (!Integer.valueOf(1).equals(role)) {
            throw new BizException(403, "仅管理员可操作");
        }
        BlogComment comment = commentMapper.selectById(id);
        if (comment == null) throw new BizException("评论不存在");
        comment.setStatus(status);
        commentMapper.updateById(comment);
        log.info("Comment {} status updated to {}", id, status);
    }


}
