package com.techblog.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.techblog.entity.BlogArticle;
import com.techblog.entity.BlogArticleFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface BlogArticleFavoriteMapper extends BaseMapper<BlogArticleFavorite> {

    @Select("SELECT a.* FROM blog_article a " +
            "JOIN blog_article_favorite f ON a.id = f.article_id " +
            "WHERE f.user_id = #{userId} " +
            "${ew.customSqlSegment} " +
            "ORDER BY f.created_at DESC")
    IPage<BlogArticle> selectUserFavoriteArticles(IPage<BlogArticle> page, @Param(Constants.WRAPPER) Wrapper<BlogArticle> queryWrapper, @Param("userId") Long userId);
}