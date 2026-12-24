package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统登录用户实体（对应 wms_sys_user）
 */
@Data
@TableName("wms_sys_user")
public class WmsSysUser {

    /** 用户ID */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** 登录账号 */
    private String username;

    /** 密码哈希(SHA-256加盐) */
    private String passwordHash;

    /** 加密盐值 */
    private String salt;

    /** 显示名称 */
    private String displayName;

    /** 角色：ADMIN / OPERATOR */
    private String role;

    /** 状态：1启用 / 0停用 */
    private String status;

    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;

    /** 创建人 */
    private String createBy;

    /** 创建日期 */
    private LocalDateTime createTime;

    /** 更新人 */
    private String updateBy;

    /** 更新日期 */
    private LocalDateTime updateTime;
}
