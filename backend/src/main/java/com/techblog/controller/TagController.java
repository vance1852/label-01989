package com.techblog.controller;

import com.techblog.config.OpLog;
import com.techblog.dto.R;
import com.techblog.entity.BlogTag;
import com.techblog.service.TagService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tag")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping("/list")
    public R<?> list() {
        return R.ok(tagService.list());
    }

    @OpLog("创建标签")
    @PostMapping
    public R<?> create(@Valid @RequestBody BlogTag tag, HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (!Integer.valueOf(1).equals(role)) throw new com.techblog.config.BizException(403, "仅管理员可操作");
        return R.ok(tagService.create(tag));
    }

    @OpLog("删除标签")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (!Integer.valueOf(1).equals(role)) throw new com.techblog.config.BizException(403, "仅管理员可操作");
        tagService.delete(id);
        return R.ok();
    }
}
