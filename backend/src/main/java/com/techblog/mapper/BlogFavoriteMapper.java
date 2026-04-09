package com.techblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.techblog.entity.BlogFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface BlogFavoriteMapper extends BaseMapper<BlogFavorite> {

    @Select("SELECT COUNT(*) FROM blog_favorite WHERE article_id = #{articleId}")
    int countByArticleId(@Param("articleId") Long articleId);

    @Select("SELECT bf.*, ba.title, ba.cover_image, ba.summary, ba.created_at as article_created_at, " +
            "ba.view_count as viewCount, " +
            "(SELECT COUNT(*) FROM blog_favorite WHERE article_id = ba.id) as favoriteCount, " +
            "su.nickname as author_name, su.avatar as author_avatar " +
            "FROM blog_favorite bf " +
            "JOIN blog_article ba ON bf.article_id = ba.id " +
            "JOIN sys_user su ON ba.author_id = su.id " +
            "WHERE bf.user_id = #{userId} AND ba.status = 1 " +
            "ORDER BY bf.created_at DESC " +
            "LIMIT #{size} OFFSET #{offset}")
    List<Map<String, Object>> selectUserFavoritesWithArticleInfo(@Param("userId") Long userId, @Param("offset") int offset, @Param("size") int size);

    @Select("SELECT COUNT(*) FROM blog_favorite bf JOIN blog_article ba ON bf.article_id = ba.id " +
            "WHERE bf.user_id = #{userId} AND ba.status = 1")
    int countUserFavorites(@Param("userId") Long userId);
}