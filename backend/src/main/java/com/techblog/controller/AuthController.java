package com.techblog.controller;

import com.techblog.config.OpLog;
import com.techblog.dto.LoginRequest;
import com.techblog.dto.R;
import com.techblog.dto.RegisterRequest;
import com.techblog.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public R<?> login(@Valid @RequestBody LoginRequest req) {
        return R.ok(authService.login(req));
    }

    @PostMapping("/register")
    public R<?> register(@Valid @RequestBody RegisterRequest req) {
        return R.ok(authService.register(req));
    }

    @GetMapping("/me")
    public R<?> me(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return R.ok(authService.getMe(userId));
    }

    // ========== Admin: User Management ==========

    @GetMapping("/users")
    public R<?> listUsers(HttpServletRequest request,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "20") int size) {
        Integer role = (Integer) request.getAttribute("role");
        if (!Integer.valueOf(1).equals(role)) throw new com.techblog.config.BizException(403, "仅管理员可操作");
        return R.ok(authService.listUsers(page, size));
    }

    @OpLog("更新用户角色")
    @PutMapping("/users/{id}/role")
    public R<?> updateRole(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> body,
                           HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (!Integer.valueOf(1).equals(role)) throw new com.techblog.config.BizException(403, "仅管理员可操作");
        authService.updateRole(id, body.get("role"));
        return R.ok();
    }

    @OpLog("禁用/启用用户")
    @PutMapping("/users/{id}/status")
    public R<?> updateStatus(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> body,
                             HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (!Integer.valueOf(1).equals(role)) throw new com.techblog.config.BizException(403, "仅管理员可操作");
        authService.updateStatus(id, body.get("status"));
        return R.ok();
    }

    @OpLog("删除用户")
    @DeleteMapping("/users/{id}")
    public R<?> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        if (!Integer.valueOf(1).equals(role)) throw new com.techblog.config.BizException(403, "仅管理员可操作");
        if (id.equals(currentUserId)) throw new com.techblog.config.BizException("不能删除自己");
        authService.deleteUser(id);
        return R.ok();
    }

    @OpLog("编辑用户信息")
    @PutMapping("/users/{id}")
    public R<?> updateUser(@PathVariable Long id, @RequestBody java.util.Map<String, String> body,
                           HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (!Integer.valueOf(1).equals(role)) throw new com.techblog.config.BizException(403, "仅管理员可操作");
        authService.updateUser(id, body.get("nickname"), body.get("email"));
        return R.ok();
    }
}
