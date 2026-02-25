package com.techblog.controller;

import com.techblog.config.OpLog;
import com.techblog.dto.R;
import com.techblog.entity.BlogCategory;
import com.techblog.service.CategoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/list")
    public R<?> list() {
        return R.ok(categoryService.list());
    }

    @OpLog("创建分类")
    @PostMapping
    public R<?> create(@Valid @RequestBody BlogCategory category, HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (!Integer.valueOf(1).equals(role)) throw new com.techblog.config.BizException(403, "仅管理员可操作");
        return R.ok(categoryService.create(category));
    }

    @OpLog("更新分类")
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody BlogCategory category, HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (!Integer.valueOf(1).equals(role)) throw new com.techblog.config.BizException(403, "仅管理员可操作");
        return R.ok(categoryService.update(id, category));
    }

    @OpLog("删除分类")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (!Integer.valueOf(1).equals(role)) throw new com.techblog.config.BizException(403, "仅管理员可操作");
        categoryService.delete(id);
        return R.ok();
    }
}
