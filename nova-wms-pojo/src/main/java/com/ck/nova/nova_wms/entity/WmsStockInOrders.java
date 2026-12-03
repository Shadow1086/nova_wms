package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 入库单主表实体，对应表 wms_stock_in_orders
 */
@Data
@TableName("wms_stock_in_orders")
public class WmsStockInOrders {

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

    /** 入库单号 */
    private String orderNumber;

    /** 入库类型 */
    private String orderType;

    /** 来源单号 */
    private String sourceNumber;

    /** 货主ID */
    private String ownerId;

    /** 预计到货时间 */
    private LocalDateTime expectedArrivalTime;

    /** 状态 */
    private String status;

    /** 备注 */
    private String remarks;

    /** 预期总数量 */
    private Integer totalExpectedQuantity;

    /** 实际收货总量 */
    private Integer totalReceivedQuantity;

    /** 已上架总量 */
    private Integer totalShelvedQuantity;

    /** 不良品总数量 */
    private Integer totalDefectiveQuantity;

    /** 仓库ID */
    private String warehouseId;

    /** 租户ID */
    private Integer tenantId;
}
