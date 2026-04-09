package com.techblog.controller;

import com.techblog.config.OpLog;
import com.techblog.dto.ArticleRequest;
import com.techblog.dto.R;
import com.techblog.service.ArticleService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/article")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping("/list")
    public R<?> list(@RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "10") int size,
                     @RequestParam(required = false) Long categoryId,
                     @RequestParam(required = false) String keyword,
                     @RequestParam(required = false) Integer status,
                     @RequestParam(required = false) Long authorId) {
        return R.ok(articleService.list(page, size, categoryId, keyword, status, authorId));
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return R.ok(articleService.getById(id, userId));
    }

    @OpLog("创建文章")
    @PostMapping
    public R<?> create(@Valid @RequestBody ArticleRequest req, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return R.ok(articleService.create(req, userId));
    }

    @OpLog("更新文章")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody ArticleRequest req, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        return R.ok(articleService.update(id, req, userId, role));
    }

    @OpLog("删除文章")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        articleService.delete(id, userId, role);
        return R.ok();
    }
}
