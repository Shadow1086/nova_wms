package com.ck.nova.nova_wms.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.ck.it.constant.ResultCode;
import com.ck.it.exception.BusinessException;
import com.ck.nova.nova_wms.config.AuthContext;
import com.ck.nova.nova_wms.vo.LoginUserVo;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 轻量认证服务：内置管理员与库管员双角色账号，基于 SHA-256 加盐校验与内存会话（24小时有效）
 */
@Service
public class AuthService {

    private static final String PASSWORD_SALT = "nova_wms_salt_2026";
    private static final long TOKEN_TTL_HOURS = 24L;

    /** 内置账号表：username -> AccountRecord */
    private final Map<String, AccountRecord> accounts = new ConcurrentHashMap<>();

    /** 在线会话表：token -> TokenSession */
    private final Map<String, TokenSession> sessions = new ConcurrentHashMap<>();

    public AuthService() {
        registerAccount("admin", "admin123", "ADMIN", "系统管理员");
        registerAccount("operator", "123456", "OPERATOR", "库管员");
    }

    private void registerAccount(String username, String rawPassword, String role, String displayName) {
        String hash = hashPassword(rawPassword);
        accounts.put(username, new AccountRecord(username, hash, role, displayName));
    }

    private String hashPassword(String rawPassword) {
        return DigestUtil.sha256Hex(PASSWORD_SALT + ":" + rawPassword);
    }

    /**
     * 用户名密码登录
     */
    public LoginUserVo login(String username, String password) {
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户名和密码不能为空");
        }
        AccountRecord account = accounts.get(username.trim());
        if (account == null || !account.passwordHash().equals(hashPassword(password))) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        String token = IdUtil.fastSimpleUUID();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(TOKEN_TTL_HOURS);
        sessions.put(token, new TokenSession(account.username(), account.role(), account.displayName(), expiresAt));
        return LoginUserVo.builder()
                .token(token)
                .username(account.username())
                .role(account.role())
                .displayName(account.displayName())
                .expiresAt(expiresAt)
                .build();
    }

    /**
     * 校验令牌并返回会话信息，过期或不存在返回 null
     */
    public TokenSession verifyToken(String token) {
        if (StrUtil.isBlank(token)) {
            return null;
        }
        TokenSession session = sessions.get(token.trim());
        if (session == null) {
            return null;
        }
        if (session.expiresAt().isBefore(LocalDateTime.now())) {
            sessions.remove(token.trim());
            return null;
        }
        return session;
    }

    /**
     * 注销登录态
     */
    public void logout(String token) {
        if (StrUtil.isNotBlank(token)) {
            sessions.remove(token.trim());
        }
    }

    /**
     * 获取当前登录用户信息
     */
    public LoginUserVo getCurrentUser() {
        AuthContext.AuthUser user = AuthContext.get();
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "未登录或登录已过期");
        }
        return LoginUserVo.builder()
                .username(user.getUsername())
                .role(user.getRole())
                .displayName(user.getDisplayName())
                .build();
    }

    private record AccountRecord(String username, String passwordHash, String role, String displayName) {
    }

    public record TokenSession(String username, String role, String displayName, LocalDateTime expiresAt) {
    }
}
