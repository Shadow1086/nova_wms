package com.ck.nova.nova_wms.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ck.it.constant.ResultCode;
import com.ck.it.exception.BusinessException;
import com.ck.nova.nova_wms.config.AuthContext;
import com.ck.nova.nova_wms.entity.WmsSysUser;
import com.ck.nova.nova_wms.mapper.WmsSysUserMapper;
import com.ck.nova.nova_wms.vo.LoginUserVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 认证服务：基于数据库表 wms_sys_user 做账号与 SHA-256 加盐校验，维护 24 小时有效会话令牌
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final long TOKEN_TTL_HOURS = 24L;

    private final WmsSysUserMapper sysUserMapper;

    /** 在线会话表：token -> TokenSession */
    private final Map<String, TokenSession> sessions = new ConcurrentHashMap<>();

    private String hashPassword(String salt, String rawPassword) {
        return DigestUtil.sha256Hex(salt + ":" + rawPassword);
    }

    /**
     * 用户名密码登录（查询 wms_sys_user 表校验并更新最后登录时间）
     */
    public LoginUserVo login(String username, String password) {
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户名和密码不能为空");
        }
        String cleanUsername = username.trim();
        WmsSysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<WmsSysUser>()
                .eq(WmsSysUser::getUsername, cleanUsername)
                .last("LIMIT 1"));
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if ("0".equals(user.getStatus())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "该账号已被停用，请联系管理员");
        }
        String expectedHash = hashPassword(user.getSalt(), password);
        if (!expectedHash.equals(user.getPasswordHash())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }

        LocalDateTime now = LocalDateTime.now();
        sysUserMapper.update(null, new LambdaUpdateWrapper<WmsSysUser>()
                .eq(WmsSysUser::getId, user.getId())
                .set(WmsSysUser::getLastLoginTime, now)
                .set(WmsSysUser::getUpdateBy, user.getUsername())
                .set(WmsSysUser::getUpdateTime, now));

        String token = IdUtil.fastSimpleUUID();
        LocalDateTime expiresAt = now.plusHours(TOKEN_TTL_HOURS);
        sessions.put(token, new TokenSession(
                user.getId(), user.getUsername(), user.getRole(), user.getDisplayName(), expiresAt));

        return LoginUserVo.builder()
                .id(user.getId())
                .token(token)
                .username(user.getUsername())
                .role(user.getRole())
                .displayName(user.getDisplayName())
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
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .displayName(user.getDisplayName())
                .build();
    }

    public record TokenSession(String id, String username, String role, String displayName, LocalDateTime expiresAt) {
    }
}
