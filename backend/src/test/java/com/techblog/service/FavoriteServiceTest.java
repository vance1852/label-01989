package com.techblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techblog.config.BizException;
import com.techblog.entity.BlogArticle;
import com.techblog.entity.BlogArticleFavorite;
import com.techblog.entity.SysUser;
import com.techblog.mapper.BlogArticleFavoriteMapper;
import com.techblog.mapper.BlogArticleMapper;
import com.techblog.mapper.SysUserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private BlogArticleFavoriteMapper favoriteMapper;

    @Mock
    private BlogArticleMapper articleMapper;

    @Mock
    private SysUserMapper userMapper;

    @InjectMocks
    private FavoriteService favoriteService;

    private BlogArticle publishedArticle;
    private BlogArticle draftArticle;
    private BlogArticleFavorite favorite;
    private SysUser user;

    @BeforeEach
    void setUp() {
        // 初始化已发布文章
        publishedArticle = new BlogArticle();
        publishedArticle.setId(1L);
        publishedArticle.setAuthorId(1L);
        publishedArticle.setTitle("Test Article");
        publishedArticle.setStatus(1);
        publishedArticle.setViewCount(100);
        publishedArticle.setFavoriteCount(5);

        // 初始化草稿文章
        draftArticle = new BlogArticle();
        draftArticle.setId(2L);
        draftArticle.setAuthorId(1L);
        draftArticle.setTitle("Draft Article");
        draftArticle.setStatus(0);
        draftArticle.setViewCount(0);
        draftArticle.setFavoriteCount(0);

        // 初始化收藏记录
        favorite = new BlogArticleFavorite();
        favorite.setId(1L);
        favorite.setUserId(1L);
        favorite.setArticleId(1L);
        favorite.setCreatedAt(LocalDateTime.now());

        // 初始化用户
        user = new SysUser();
        user.setId(1L);
        user.setNickname("Test User");
        user.setAvatar("avatar.jpg");
    }

    @Test
    @DisplayName("正常收藏文章流程 - 成功收藏")
    void favoriteArticle_Success() {
        // Given
        when(articleMapper.selectById(1L)).thenReturn(publishedArticle);
        when(favoriteMapper.countByUserIdAndArticleId(1L, 1L)).thenReturn(0);
        when(favoriteMapper.insert(any(BlogArticleFavorite.class))).thenReturn(1);
        when(articleMapper.updateById(any(BlogArticle.class))).thenReturn(1);

        // When
        boolean result = favoriteService.favoriteArticle(1L, 1L);

        // Then
        assertTrue(result);
        verify(favoriteMapper).insert(any(BlogArticleFavorite.class));
        verify(articleMapper).updateById(argThat(article ->
            article.getFavoriteCount() == 6
        ));
    }

    @Test
    @DisplayName("重复收藏的幂等性处理 - 返回false不重复收藏")
    void favoriteArticle_Idempotent_ReturnsFalse() {
        // Given
        when(articleMapper.selectById(1L)).thenReturn(publishedArticle);
        when(favoriteMapper.countByUserIdAndArticleId(1L, 1L)).thenReturn(1);

        // When
        boolean result = favoriteService.favoriteArticle(1L, 1L);

        // Then
        assertFalse(result);
        verify(favoriteMapper, never()).insert(any());
        verify(articleMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("收藏不存在的文章 - 抛出BizException")
    void favoriteArticle_ArticleNotFound_ThrowsException() {
        // Given
        when(articleMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, () ->
            favoriteService.favoriteArticle(1L, 999L)
        );
        assertEquals("文章不存在", exception.getMessage());
    }

    @Test
    @DisplayName("收藏未发布的文章 - 抛出BizException")
    void favoriteArticle_DraftArticle_ThrowsException() {
        // Given
        when(articleMapper.selectById(2L)).thenReturn(draftArticle);

        // When & Then
        BizException exception = assertThrows(BizException.class, () ->
            favoriteService.favoriteArticle(1L, 2L)
        );
        assertEquals("文章未发布，无法收藏", exception.getMessage());
    }

    @Test
    @DisplayName("正常取消收藏流程 - 成功取消")
    void unfavoriteArticle_Success() {
        // Given
        when(articleMapper.selectById(1L)).thenReturn(publishedArticle);
        when(favoriteMapper.countByUserIdAndArticleId(1L, 1L)).thenReturn(1);
        when(favoriteMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);
        when(articleMapper.updateById(any(BlogArticle.class))).thenReturn(1);

        // When
        boolean result = favoriteService.unfavoriteArticle(1L, 1L);

        // Then
        assertTrue(result);
        verify(favoriteMapper).delete(any(LambdaQueryWrapper.class));
        verify(articleMapper).updateById(argThat(article ->
            article.getFavoriteCount() == 4
        ));
    }

    @Test
    @DisplayName("取消未收藏的文章 - 返回false")
    void unfavoriteArticle_NotFavorited_ReturnsFalse() {
        // Given
        when(articleMapper.selectById(1L)).thenReturn(publishedArticle);
        when(favoriteMapper.countByUserIdAndArticleId(1L, 1L)).thenReturn(0);

        // When
        boolean result = favoriteService.unfavoriteArticle(1L, 1L);

        // Then
        assertFalse(result);
        verify(favoriteMapper, never()).delete(any());
        verify(articleMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("取消收藏不存在的文章 - 抛出BizException")
    void unfavoriteArticle_ArticleNotFound_ThrowsException() {
        // Given
        when(articleMapper.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, () ->
            favoriteService.unfavoriteArticle(1L, 999L)
        );
        assertEquals("文章不存在", exception.getMessage());
    }

    @Test
    @DisplayName("检查用户是否已收藏 - 已收藏返回true")
    void isFavorited_True() {
        // Given
        when(favoriteMapper.countByUserIdAndArticleId(1L, 1L)).thenReturn(1);

        // When
        boolean result = favoriteService.isFavorited(1L, 1L);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("检查用户是否已收藏 - 未收藏返回false")
    void isFavorited_False() {
        // Given
        when(favoriteMapper.countByUserIdAndArticleId(1L, 1L)).thenReturn(0);

        // When
        boolean result = favoriteService.isFavorited(1L, 1L);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("未登录用户检查收藏状态 - 返回false")
    void isFavorited_NullUserId_ReturnsFalse() {
        // When
        boolean result = favoriteService.isFavorited(null, 1L);

        // Then
        assertFalse(result);
        verify(favoriteMapper, never()).countByUserIdAndArticleId(any(), any());
    }

    @Test
    @DisplayName("获取文章收藏数 - 返回正确计数")
    void getFavoriteCount_ReturnsCorrectCount() {
        // Given
        when(favoriteMapper.countByArticleId(1L)).thenReturn(10);

        // When
        int count = favoriteService.getFavoriteCount(1L);

        // Then
        assertEquals(10, count);
    }

    @Test
    @DisplayName("收藏计数的准确性 - 多次收藏后计数正确")
    void favoriteCount_Accuracy() {
        // Given - 初始收藏数为0
        BlogArticle article = new BlogArticle();
        article.setId(3L);
        article.setStatus(1);
        article.setFavoriteCount(0);

        when(articleMapper.selectById(3L)).thenReturn(article);
        when(favoriteMapper.countByUserIdAndArticleId(any(), eq(3L))).thenReturn(0);
        when(favoriteMapper.insert(any(BlogArticleFavorite.class))).thenReturn(1);
        when(articleMapper.updateById(any(BlogArticle.class))).thenReturn(1);

        // When - 用户1收藏
        favoriteService.favoriteArticle(1L, 3L);

        // Then - 验证更新后的计数为1
        verify(articleMapper).updateById(argThat(a -> a.getFavoriteCount() == 1));

        // Reset mocks for second favorite
        reset(articleMapper);
        article.setFavoriteCount(1);
        when(articleMapper.selectById(3L)).thenReturn(article);
        when(articleMapper.updateById(any(BlogArticle.class))).thenReturn(1);

        // When - 用户2收藏
        favoriteService.favoriteArticle(2L, 3L);

        // Then - 验证更新后的计数为2
        verify(articleMapper).updateById(argThat(a -> a.getFavoriteCount() == 2));
    }

    @Test
    @DisplayName("获取用户收藏列表 - 返回分页结果")
    void getUserFavorites_ReturnsPagedResults() {
        // Given
        BlogArticleFavorite fav1 = new BlogArticleFavorite();
        fav1.setId(1L);
        fav1.setUserId(1L);
        fav1.setArticleId(1L);
        fav1.setCreatedAt(LocalDateTime.now());

        BlogArticleFavorite fav2 = new BlogArticleFavorite();
        fav2.setId(2L);
        fav2.setUserId(1L);
        fav2.setArticleId(2L);
        fav2.setCreatedAt(LocalDateTime.now());

        List<BlogArticleFavorite> favorites = Arrays.asList(fav1, fav2);
        Page<BlogArticleFavorite> page = new Page<>(1, 10);
        page.setRecords(favorites);
        page.setTotal(2);

        when(favoriteMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
            .thenReturn(page);
        when(articleMapper.selectById(1L)).thenReturn(publishedArticle);
        when(articleMapper.selectById(2L)).thenReturn(draftArticle);
        when(userMapper.selectById(1L)).thenReturn(user);

        // When
        Map<String, Object> result = favoriteService.getUserFavorites(1L, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(2L, result.get("total"));
        assertEquals(1, result.get("page"));
        assertEquals(10, result.get("size"));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> records = (List<Map<String, Object>>) result.get("records");
        assertEquals(2, records.size());
        assertEquals("Test Article", records.get(0).get("title"));
    }

    @Test
    @DisplayName("获取用户空收藏列表 - 返回空结果")
    void getUserFavorites_EmptyList() {
        // Given
        Page<BlogArticleFavorite> page = new Page<>(1, 10);
        page.setRecords(Collections.emptyList());
        page.setTotal(0);

        when(favoriteMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
            .thenReturn(page);

        // When
        Map<String, Object> result = favoriteService.getUserFavorites(1L, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(0L, result.get("total"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> records = (List<Map<String, Object>>) result.get("records");
        assertTrue(records.isEmpty());
    }

    @Test
    @DisplayName("取消收藏时收藏数不会为负数")
    void unfavoriteArticle_CountNeverNegative() {
        // Given - 收藏数为0的文章
        BlogArticle article = new BlogArticle();
        article.setId(4L);
        article.setStatus(1);
        article.setFavoriteCount(0);

        when(articleMapper.selectById(4L)).thenReturn(article);
        when(favoriteMapper.countByUserIdAndArticleId(1L, 4L)).thenReturn(1);
        when(favoriteMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);
        when(articleMapper.updateById(any(BlogArticle.class))).thenReturn(1);

        // When
        favoriteService.unfavoriteArticle(1L, 4L);

        // Then - 验证收藏数不会变成负数
        verify(articleMapper).updateById(argThat(a ->
            a.getFavoriteCount() == 0
        ));
    }
}
