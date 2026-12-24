-- ============================================================================
-- 新增系统登录用户表 wms_sys_user（支持数据库级账号持久化、加盐哈希校验与角色区分）
-- 说明：表名以 wms_ 开头，自动纳入 BackupService 备份与恢复范围
-- ============================================================================

USE `study_mysql`;

CREATE TABLE IF NOT EXISTS `wms_sys_user` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '登录账号',
  `password_hash` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码哈希(SHA-256加盐)',
  `salt` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '加密盐值',
  `display_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '显示名称',
  `role` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色(ADMIN/OPERATOR)',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '1' COMMENT '状态(1启用/0停用)',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'system' COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'system' COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日期',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_wms_sys_user_username` (`username`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='系统登录用户表';

-- 初始化默认双角色账号：
--   admin    / admin123 (ADMIN    - 系统管理员)
--   operator / 123456   (OPERATOR - 库管员)
INSERT INTO `wms_sys_user`
  (`id`, `username`, `password_hash`, `salt`, `display_name`, `role`, `status`, `create_by`)
VALUES
  ('u-admin-001', 'admin', 'f3a9d5ba10906d6f65627170c1caaac8aa29b4e55027863ce40927bb5413744d', 'nova_wms_admin_2026', '系统管理员', 'ADMIN', '1', 'system'),
  ('u-operator-001', 'operator', '7b5af5d0f472e5d60cecec1f6ccb68a5a4f6617d281b8a7fec9cd37c4b8c7789', 'nova_wms_op_2026', '库管员', 'OPERATOR', '1', 'system')
ON DUPLICATE KEY UPDATE
  `display_name` = VALUES(`display_name`),
  `role` = VALUES(`role`),
  `status` = VALUES(`status`);
