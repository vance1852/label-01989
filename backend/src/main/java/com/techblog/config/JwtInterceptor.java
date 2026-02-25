package com.techblog.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    /** Paths that allow anonymous GET access (public read endpoints) */
    private static final java.util.Set<String> PUBLIC_GET_PATTERNS = java.util.Set.of(
            "/api/article/list", "/api/category/list", "/api/tag/list", "/api/comment/list"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = request.getHeader("Authorization");
        boolean hasToken = token != null && token.startsWith("Bearer ");

        // Allow anonymous GET on public endpoints and article detail
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            String uri = request.getRequestURI();
            boolean isPublic = PUBLIC_GET_PATTERNS.contains(uri)
                    || uri.matches("/api/article/\\d+");
            if (isPublic && !hasToken) {
                return true; // anonymous read allowed
            }
        }

        if (!hasToken) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录\"}");
            return false;
        }
        try {
            token = token.substring(7);
            var claims = jwtUtil.parseToken(token);
            request.setAttribute("userId", Long.parseLong(claims.getSubject()));
            request.setAttribute("role", claims.get("role", Integer.class));
            return true;
        } catch (Exception e) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\"}");
            return false;
        }
    }
}
