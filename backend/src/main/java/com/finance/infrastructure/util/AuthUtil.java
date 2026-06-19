package com.finance.infrastructure.util;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 认证工具类 - 用于验证用户权限
 */
@Component
public class AuthUtil {
    private final JwtUtil jwtUtil;

    public AuthUtil(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * 从请求头中获取JWT token
     */
    public String getTokenFromRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    /**
     * 获取当前登录用户的ID
     */
    public Long getCurrentUserId() {
        String token = getTokenFromRequest();
        if (token == null) {
            return null;
        }
        try {
            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 验证用户是否有权访问指定的userId数据
     * 只有当前用户或管理员才能访问
     */
    public boolean hasAccessToUser(Long requestedUserId) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return false;
        }
        // 用户只能访问自己的数据
        return currentUserId.equals(requestedUserId);
    }

    /**
     * 验证用户是否有权访问指定的账户
     */
    public boolean hasAccessToAccount(Long accountId, Long accountUserId) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return false;
        }
        return currentUserId.equals(accountUserId);
    }
}
