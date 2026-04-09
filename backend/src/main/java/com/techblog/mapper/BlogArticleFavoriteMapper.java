package com.techblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.techblog.entity.BlogArticleFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface BlogArticleFavoriteMapper extends BaseMapper<BlogArticleFavorite> {

    @Select("SELECT COUNT(*) FROM blog_article_favorite WHERE article_id = #{articleId}")
    int countByArticleId(@Param("articleId") Long articleId);

    @Select("SELECT COUNT(*) FROM blog_article_favorite WHERE user_id = #{userId} AND article_id = #{articleId}")
    int countByUserIdAndArticleId(@Param("userId") Long userId, @Param("articleId") Long articleId);
}
