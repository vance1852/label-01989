package com.techblog.controller;

import com.techblog.config.OpLog;
import com.techblog.dto.R;
import com.techblog.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/list")
    public R<?> list(@RequestParam(required = false) Long articleId,
                     @RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "20") int size,
                     HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        boolean includeHidden = Integer.valueOf(1).equals(role);
        return R.ok(commentService.list(articleId, page, size, includeHidden));
    }

    @OpLog("发表评论")
    @PostMapping
    public R<?> create(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long articleId = Long.valueOf(body.get("articleId").toString());
        String content = (String) body.get("content");
        if (content == null || content.isBlank()) {
            return R.fail("评论内容不能为空");
        }
        Long userId = (Long) request.getAttribute("userId");
        return R.ok(commentService.create(articleId, content, userId));
    }

    @OpLog("删除评论")
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        commentService.delete(id, userId, role);
        return R.ok();
    }

    @OpLog("审核评论")
    @PutMapping("/{id}/status")
    public R<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body,
                             HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (!Integer.valueOf(1).equals(role)) throw new com.techblog.config.BizException(403, "仅管理员可操作");
        commentService.updateStatus(id, body.get("status"), role);
        return R.ok();
    }
}
