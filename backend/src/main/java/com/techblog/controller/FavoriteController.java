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

    @OpLog("收藏文章")
    @PostMapping("/{articleId}")
    public R<?> favorite(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.favorite(articleId, userId);
        return R.ok();
    }

    @OpLog("取消收藏文章")
    @DeleteMapping("/{articleId}")
    public R<?> unfavorite(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.unfavorite(articleId, userId);
        return R.ok();
    }

    @GetMapping("/status/{articleId}")
    public R<?> isFavorited(@PathVariable Long articleId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return R.ok(favoriteService.isFavorited(articleId, userId));
    }

    @GetMapping("/my")
    public R<?> getMyFavorites(@RequestParam(defaultValue = "1") int page,
                                @RequestParam(defaultValue = "10") int size,
                                HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return R.ok(favoriteService.getUserFavorites(page, size, userId));
    }
}