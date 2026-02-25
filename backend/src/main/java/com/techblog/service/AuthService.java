package com.techblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techblog.config.BizException;
import com.techblog.config.JwtUtil;
import com.techblog.dto.LoginRequest;
import com.techblog.dto.RegisterRequest;
import com.techblog.entity.SysUser;
import com.techblog.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final JwtUtil jwtUtil;

    public Map<String, Object> login(LoginRequest req) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, req.getUsername()));
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (!user.getPassword().equals(md5(req.getPassword()))) {
            throw new BizException("密码错误");
        }
        if (Integer.valueOf(0).equals(user.getStatus())) {
            throw new BizException("账号已被禁用，请联系管理员");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        log.info("User logged in: {}", user.getUsername());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitize(user));
        return result;
    }

    public Map<String, Object> register(RegisterRequest req) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, req.getUsername()));
        if (count > 0) {
            throw new BizException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(req.getUsername());
        user.setPassword(md5(req.getPassword()));
        user.setNickname(req.getNickname());
        user.setEmail(req.getEmail());
        user.setRole(0);
        user.setStatus(1);
        user.setAvatar("");
        userMapper.insert(user);
        log.info("User registered: {}", user.getUsername());
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitize(user));
        return result;
    }

    public SysUser getMe(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) throw new BizException("用户不存在");
        return sanitize(user);
    }

    private SysUser sanitize(SysUser user) {
        user.setPassword(null);
        return user;
    }

    // ========== Admin: User Management ==========

    public Map<String, Object> listUsers(int page, int size) {
        Page<SysUser> p = new Page<>(page, size);
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        qw.orderByDesc(SysUser::getCreatedAt);
        userMapper.selectPage(p, qw);
        List<SysUser> records = p.getRecords().stream().map(this::sanitize).collect(java.util.stream.Collectors.toList());
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", p.getTotal());
        return result;
    }

    public void updateRole(Long userId, Integer role) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) throw new BizException("用户不存在");
        if (userId == 1L) throw new BizException("不能修改超级管理员角色");
        user.setRole(role);
        userMapper.updateById(user);
        log.info("User {} role updated to {}", userId, role);
    }

    public void updateStatus(Long userId, Integer status) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) throw new BizException("用户不存在");
        if (userId == 1L) throw new BizException("不能禁用超级管理员");
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("User {} status updated to {}", userId, status);
    }

    public void deleteUser(Long userId) {
        if (userId == 1L) throw new BizException("不能删除超级管理员");
        userMapper.deleteById(userId);
        log.info("User deleted: {}", userId);
    }

    public void updateUser(Long userId, String nickname, String email) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) throw new BizException("用户不存在");
        if (nickname != null && !nickname.isBlank()) user.setNickname(nickname);
        if (email != null) user.setEmail(email);
        userMapper.updateById(user);
        log.info("User {} info updated", userId);
    }

    private String md5(String input) {
        return DigestUtils.md5DigestAsHex(input.getBytes(StandardCharsets.UTF_8));
    }
}
