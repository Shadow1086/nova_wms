package com.ck.nova.nova_wms.config;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 当前请求认证上下文（基于 ThreadLocal 存储当前登录用户）
 */
public final class AuthContext {

    private static final ThreadLocal<AuthUser> CONTEXT = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(String id, String username, String role, String displayName) {
        CONTEXT.set(new AuthUser(id, username, role, displayName));
    }

    public static AuthUser get() {
        return CONTEXT.get();
    }

    public static String getUserId() {
        AuthUser user = CONTEXT.get();
        return user != null ? user.getId() : null;
    }

    public static String getUsername() {
        AuthUser user = CONTEXT.get();
        return user != null ? user.getUsername() : null;
    }

    public static String getUsernameOrDefault() {
        String username = getUsername();
        return username != null ? username : "system";
    }

    public static String getRole() {
        AuthUser user = CONTEXT.get();
        return user != null ? user.getRole() : null;
    }

    public static void clear() {
        CONTEXT.remove();
    }

    @Data
    @AllArgsConstructor
    public static class AuthUser {
        private String id;
        private String username;
        private String role;
        private String displayName;
    }
}
