package com.techblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.techblog.config.BizException;
import com.techblog.entity.BlogArticle;
import com.techblog.entity.BlogFavorite;
import com.techblog.mapper.BlogArticleMapper;
import com.techblog.mapper.BlogFavoriteMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private BlogFavoriteMapper favoriteMapper;

    @Mock
    private BlogArticleMapper articleMapper;

    @InjectMocks
    private FavoriteService favoriteService;

    @Test
    void favorite_ShouldSuccess_WhenNormal() {
        Long articleId = 1L;
        Long userId = 1L;
        
        BlogArticle article = new BlogArticle();
        article.setId(articleId);
        article.setStatus(1);
        when(articleMapper.selectById(articleId)).thenReturn(article);
        when(favoriteMapper.insert(any(BlogFavorite.class))).thenReturn(1);

        assertDoesNotThrow(() -> favoriteService.favorite(articleId, userId));
        verify(favoriteMapper, times(1)).insert(any(BlogFavorite.class));
    }

    @Test
    void favorite_ShouldBeIdempotent_WhenDuplicate() {
        Long articleId = 1L;
        Long userId = 1L;
        
        BlogArticle article = new BlogArticle();
        article.setId(articleId);
        article.setStatus(1);
        when(articleMapper.selectById(articleId)).thenReturn(article);
        when(favoriteMapper.insert(any(BlogFavorite.class))).thenThrow(DuplicateKeyException.class);

        assertDoesNotThrow(() -> favoriteService.favorite(articleId, userId));
    }

    @Test
    void favorite_ShouldThrowException_WhenArticleNotExist() {
        Long articleId = 999L;
        Long userId = 1L;
        when(articleMapper.selectById(articleId)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, 
            () -> favoriteService.favorite(articleId, userId));
        assertEquals("文章不存在", exception.getMessage());
    }

    @Test
    void favorite_ShouldThrowException_WhenUserNotLogin() {
        Long articleId = 1L;
        Long userId = null;

        BizException exception = assertThrows(BizException.class, 
            () -> favoriteService.favorite(articleId, userId));
        assertEquals(401, exception.getCode());
    }

    @Test
    void unfavorite_ShouldSuccess_WhenNormal() {
        Long articleId = 1L;
        Long userId = 1L;
        when(favoriteMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);

        assertDoesNotThrow(() -> favoriteService.unfavorite(articleId, userId));
        verify(favoriteMapper, times(1)).delete(any(LambdaQueryWrapper.class));
    }

    @Test
    void unfavorite_ShouldBeIdempotent_WhenNotFavored() {
        Long articleId = 1L;
        Long userId = 1L;
        when(favoriteMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(0);

        assertDoesNotThrow(() -> favoriteService.unfavorite(articleId, userId));
    }

    @Test
    void unfavorite_ShouldThrowException_WhenUserNotLogin() {
        Long articleId = 1L;
        Long userId = null;

        BizException exception = assertThrows(BizException.class, 
            () -> favoriteService.unfavorite(articleId, userId));
        assertEquals(401, exception.getCode());
    }

    @Test
    void isFavored_ShouldReturnTrue_WhenFavored() {
        Long articleId = 1L;
        Long userId = 1L;
        when(favoriteMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(new BlogFavorite());

        assertTrue(favoriteService.isFavored(articleId, userId));
    }

    @Test
    void isFavored_ShouldReturnFalse_WhenNotFavored() {
        Long articleId = 1L;
        Long userId = 1L;
        when(favoriteMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertFalse(favoriteService.isFavored(articleId, userId));
    }

    @Test
    void isFavored_ShouldReturnFalse_WhenUserNotLogin() {
        Long articleId = 1L;
        Long userId = null;

        assertFalse(favoriteService.isFavored(articleId, userId));
    }

    @Test
    void getFavoriteCount_ShouldReturnCorrectNumber() {
        Long articleId = 1L;
        int expectedCount = 5;
        when(favoriteMapper.countByArticleId(articleId)).thenReturn(expectedCount);

        int count = favoriteService.getFavoriteCount(articleId);
        assertEquals(expectedCount, count);
    }

    @Test
    void getUserFavorites_ShouldReturnCorrectPagination() {
        Long userId = 1L;
        int page = 1;
        int size = 10;
        
        List<Map<String, Object>> mockRecords = List.of(
            Map.of("id", 1L, "title", "Article 1"),
            Map.of("id", 2L, "title", "Article 2")
        );
        when(favoriteMapper.selectUserFavoritesWithArticleInfo(eq(userId), eq(0), eq(size))).thenReturn(mockRecords);
        when(favoriteMapper.countUserFavorites(userId)).thenReturn(25);

        Map<String, Object> result = favoriteService.getUserFavorites(userId, page, size);
        assertEquals(mockRecords, result.get("records"));
        assertEquals(25, result.get("total"));
        assertEquals(1, result.get("page"));
        assertEquals(10, result.get("size"));
    }

    @Test
    void getUserFavorites_ShouldThrowException_WhenUserNotLogin() {
        Long userId = null;
        int page = 1;
        int size = 10;

        BizException exception = assertThrows(BizException.class, 
            () -> favoriteService.getUserFavorites(userId, page, size));
        assertEquals(401, exception.getCode());
    }

    @Test
    void favorite_ShouldThrowException_WhenArticleNotPublished() {
        Long articleId = 1L;
        Long userId = 1L;
        
        BlogArticle article = new BlogArticle();
        article.setId(articleId);
        article.setStatus(0);
        when(articleMapper.selectById(articleId)).thenReturn(article);

        BizException exception = assertThrows(BizException.class, 
            () -> favoriteService.favorite(articleId, userId));
        assertEquals("文章未发布，无法收藏", exception.getMessage());
    }
}