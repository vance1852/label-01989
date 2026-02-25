package com.techblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.techblog.config.BizException;
import com.techblog.entity.BlogCategory;
import com.techblog.mapper.BlogCategoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final BlogCategoryMapper categoryMapper;

    public List<BlogCategory> list() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<BlogCategory>().orderByAsc(BlogCategory::getSortOrder));
    }

    public BlogCategory create(BlogCategory category) {
        Long count = categoryMapper.selectCount(
                new LambdaQueryWrapper<BlogCategory>().eq(BlogCategory::getName, category.getName()));
        if (count > 0) throw new BizException("分类名已存在");
        categoryMapper.insert(category);
        log.info("Category created: {}", category.getName());
        return category;
    }

    public BlogCategory update(Long id, BlogCategory category) {
        BlogCategory existing = categoryMapper.selectById(id);
        if (existing == null) throw new BizException("分类不存在");
        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        existing.setSortOrder(category.getSortOrder());
        categoryMapper.updateById(existing);
        log.info("Category updated: {}", id);
        return existing;
    }

    public void delete(Long id) {
        categoryMapper.deleteById(id);
        log.info("Category deleted: {}", id);
    }
}
