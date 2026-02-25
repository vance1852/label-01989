package com.techblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.techblog.config.BizException;
import com.techblog.entity.BlogArticleTag;
import com.techblog.entity.BlogTag;
import com.techblog.mapper.BlogArticleTagMapper;
import com.techblog.mapper.BlogTagMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TagService {

    private final BlogTagMapper tagMapper;
    private final BlogArticleTagMapper articleTagMapper;

    public List<BlogTag> list() {
        return tagMapper.selectList(new LambdaQueryWrapper<BlogTag>().orderByAsc(BlogTag::getId));
    }

    public BlogTag create(BlogTag tag) {
        Long count = tagMapper.selectCount(
                new LambdaQueryWrapper<BlogTag>().eq(BlogTag::getName, tag.getName()));
        if (count > 0) throw new BizException("标签已存在");
        tagMapper.insert(tag);
        log.info("Tag created: {}", tag.getName());
        return tag;
    }

    public void delete(Long id) {
        Long refCount = articleTagMapper.selectCount(
                new LambdaQueryWrapper<BlogArticleTag>().eq(BlogArticleTag::getTagId, id));
        if (refCount > 0) {
            throw new BizException("该标签还被 " + refCount + " 篇文章使用，请先移除关联后再删除");
        }
        tagMapper.deleteById(id);
        log.info("Tag deleted: {}", id);
    }
}
