package com.techblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.techblog.entity.BlogCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BlogCategoryMapper extends BaseMapper<BlogCategory> {
}
