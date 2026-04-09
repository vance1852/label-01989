package com.techblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.techblog.config.BizException;
import com.techblog.entity.BlogArticle;
import com.techblog.entity.BlogArticleFavorite;
import com.techblog.mapper.BlogArticleFavoriteMapper;
import com.techblog.mapper.BlogArticleMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private BlogArticleFavoriteMapper favoriteMapper;

    @Mock
    private BlogArticleMapper articleMapper;

    @InjectMocks
    private FavoriteService favoriteService;

    @Test
    void favorite_ShouldSuccess_WhenNormal() {
        BlogArticle article = new BlogArticle();
        article.setId(1L);
        article.setStatus(1);
        article.setFavoriteCount(5);
        when(articleMapper.selectById(1L)).thenReturn(article);
        when(favoriteMapper.insert(any(BlogArticleFavorite.class))).thenReturn(1);

        favoriteService.favorite(1L, 100L);

        verify(favoriteMapper, times(1)).insert(any(BlogArticleFavorite.class));
        verify(articleMapper, times(1)).updateById(article);
        assertEquals(6, article.getFavoriteCount());
    }

    @Test
    void favorite_ShouldBeIdempotent_WhenDuplicateFavorite() {
        BlogArticle article = new BlogArticle();
        article.setId(1L);
        article.setStatus(1);
        article.setFavoriteCount(5);
        when(articleMapper.selectById(1L)).thenReturn(article);
        when(favoriteMapper.insert(any(BlogArticleFavorite.class))).thenThrow(DuplicateKeyException.class);

        favoriteService.favorite(1L, 100L);

        verify(favoriteMapper, times(1)).insert(any(BlogArticleFavorite.class));
        verify(articleMapper, never()).updateById(any(BlogArticle.class));
    }

    @Test
    void unfavorite_ShouldSuccess_WhenAlreadyFavorited() {
        BlogArticle article = new BlogArticle();
        article.setId(1L);
        article.setStatus(1);
        article.setFavoriteCount(5);
        when(articleMapper.selectById(1L)).thenReturn(article);
        when(favoriteMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);

        favoriteService.unfavorite(1L, 100L);

        verify(favoriteMapper, times(1)).delete(any(LambdaQueryWrapper.class));
        verify(articleMapper, times(1)).updateById(article);
        assertEquals(4, article.getFavoriteCount());
    }

    @Test
    void unfavorite_ShouldBeIdempotent_WhenNotFavorited() {
        BlogArticle article = new BlogArticle();
        article.setId(1L);
        article.setStatus(1);
        article.setFavoriteCount(5);
        when(articleMapper.selectById(1L)).thenReturn(article);
        when(favoriteMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(0);

        favoriteService.unfavorite(1L, 100L);

        verify(favoriteMapper, times(1)).delete(any(LambdaQueryWrapper.class));
        verify(articleMapper, never()).updateById(any(BlogArticle.class));
    }

    @Test
    void favorite_ShouldThrowException_WhenNotLoggedIn() {
        BizException exception = assertThrows(BizException.class, () -> favoriteService.favorite(1L, null));
        assertEquals(401, exception.getCode());
        assertTrue(exception.getMessage().contains("请先登录"));
    }

    @Test
    void favorite_ShouldThrowException_WhenArticleNotExists() {
        when(articleMapper.selectById(anyLong())).thenReturn(null);
        BizException exception = assertThrows(BizException.class, () -> favoriteService.favorite(999L, 100L));
        assertTrue(exception.getMessage().contains("文章不存在"));
    }

    @Test
    void favorite_ShouldThrowException_WhenArticleNotPublished() {
        BlogArticle article = new BlogArticle();
        article.setStatus(0);
        when(articleMapper.selectById(1L)).thenReturn(article);
        BizException exception = assertThrows(BizException.class, () -> favoriteService.favorite(1L, 100L));
        assertTrue(exception.getMessage().contains("未发布"));
    }

    @Test
    void isFavorited_ShouldReturnTrue_WhenFavorited() {
        when(favoriteMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        assertTrue(favoriteService.isFavorited(1L, 100L));
    }

    @Test
    void isFavorited_ShouldReturnFalse_WhenNotFavorited() {
        when(favoriteMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        assertFalse(favoriteService.isFavorited(1L, 100L));
    }

    @Test
    void isFavorited_ShouldReturnFalse_WhenUserNull() {
        assertFalse(favoriteService.isFavorited(1L, null));
    }

    @Test
    void unfavorite_ShouldThrowException_WhenNotLoggedIn() {
        BizException exception = assertThrows(BizException.class, () -> favoriteService.unfavorite(1L, null));
        assertEquals(401, exception.getCode());
        assertTrue(exception.getMessage().contains("请先登录"));
    }

    @Test
    void unfavorite_ShouldThrowException_WhenArticleNotExists() {
        when(articleMapper.selectById(anyLong())).thenReturn(null);
        BizException exception = assertThrows(BizException.class, () -> favoriteService.unfavorite(999L, 100L));
        assertTrue(exception.getMessage().contains("文章不存在"));
    }

    @Test
    void getUserFavorites_ShouldThrowException_WhenNotLoggedIn() {
        BizException exception = assertThrows(BizException.class, () -> favoriteService.getUserFavorites(1, 10, null));
        assertEquals(401, exception.getCode());
        assertTrue(exception.getMessage().contains("请先登录"));
    }
}