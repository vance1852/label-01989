package com.techblog.controller;

import com.techblog.config.OpLog;
import com.techblog.dto.R;
import com.techblog.service.FavoriteService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    /**
     * 收藏文章
     */
    @OpLog("收藏文章")
    @PostMapping("/{articleId}")
    public R<?> favorite(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return R.fail(401, "请先登录");
        }
        boolean success = favoriteService.favoriteArticle(userId, articleId);
        return success ? R.ok("收藏成功") : R.ok("已收藏");
    }

    /**
     * 取消收藏文章
     */
    @OpLog("取消收藏文章")
    @DeleteMapping("/{articleId}")
    public R<?> unfavorite(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return R.fail(401, "请先登录");
        }
        boolean success = favoriteService.unfavoriteArticle(userId, articleId);
        return success ? R.ok("取消收藏成功") : R.ok("未收藏");
    }

    /**
     * 检查是否已收藏
     */
    @GetMapping("/{articleId}/check")
    public R<?> checkFavorite(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean isFavorited = favoriteService.isFavorited(userId, articleId);
        return R.ok(isFavorited);
    }

    /**
     * 获取文章收藏数
     */
    @GetMapping("/{articleId}/count")
    public R<?> getFavoriteCount(@PathVariable Long articleId) {
        int count = favoriteService.getFavoriteCount(articleId);
        return R.ok(count);
    }

    /**
     * 获取当前用户的收藏列表
     */
    @GetMapping("/my")
    public R<?> getMyFavorites(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return R.fail(401, "请先登录");
        }
        return R.ok(favoriteService.getUserFavorites(userId, page, size));
    }
}
