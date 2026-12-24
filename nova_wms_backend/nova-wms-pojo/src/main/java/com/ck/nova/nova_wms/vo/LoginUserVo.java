package com.ck.nova.nova_wms.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 登录与当前用户信息响应对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginUserVo {

    /** 用户ID */
    private String id;

    /** 访问令牌（/api/auth/me 时可为空） */
    private String token;

    /** 用户名 */
    private String username;

    /** 角色：ADMIN / OPERATOR */
    private String role;

    /** 显示名称 */
    private String displayName;

    /** 过期时间 */
    private LocalDateTime expiresAt;
}
