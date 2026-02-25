package com.techblog.config;

import com.techblog.entity.OperationLog;
import com.techblog.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint point, OpLog opLog) throws Throwable {
        Object result = point.proceed();
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                OperationLog logEntity = new OperationLog();
                Long userId = (Long) request.getAttribute("userId");
                logEntity.setUserId(userId);
                logEntity.setAction(opLog.value());
                logEntity.setTarget(point.getSignature().toShortString());
                logEntity.setIp(getClientIp(request));
                logEntity.setCreatedAt(LocalDateTime.now());
                operationLogMapper.insert(logEntity);
                log.info("Operation: {} by user {} from {}", opLog.value(), userId, logEntity.getIp());
            }
        } catch (Exception e) {
            log.error("Failed to save operation log", e);
        }
        return result;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
