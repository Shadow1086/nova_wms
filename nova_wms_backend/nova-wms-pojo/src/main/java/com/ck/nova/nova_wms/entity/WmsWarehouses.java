package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 仓库信息实体，对应表 wms_warehouses
 */
@Data
@TableName("wms_warehouses")
public class WmsWarehouses {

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

    /** 仓库代码 */
    private String warehouseCode;

    /** 仓库名称 */
    private String warehouseName;

    /** 仓库属性 */
    private String warehouseAttr;

    /** 状态: CREATED / ACTIVE / INACTIVE */
    private String status;

    /** 租户ID */
    private Integer tenantId;
}
