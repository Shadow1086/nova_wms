package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物资类别实体，对应表 wms_product_categories
 */
@Data
@TableName("wms_product_categories")
public class WmsProductCategories {

    /** 主键 */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** 创建人 */
    private String createBy;

    /** 创建日期 */
    private LocalDateTime createTime;

    /** 更新人 */
    private String updateBy;

    /** 更新日期 */
    private LocalDateTime updateTime;

    /** 所属部门 */
    private String sysOrgCode;

    /** 类别名称 */
    private String categoryName;

    /** 父节点 */
    private String parentId;

    /** 状态 */
    private String status;

    /** 是否有子节点 */
    private String hasChild;

    /** 节点编码 */
    private String categoryCode;

    /** 租户ID */
    private Integer tenantId;
}
