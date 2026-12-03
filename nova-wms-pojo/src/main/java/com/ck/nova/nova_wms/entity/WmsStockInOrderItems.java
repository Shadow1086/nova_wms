package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 入库单明细实体，对应表 wms_stock_in_order_items
 */
@Data
@TableName("wms_stock_in_order_items")
public class WmsStockInOrderItems {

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

    /** 入库单ID */
    private String orderId;

    /** 商品ID */
    private String productId;

    /** 采购/预期数量 */
    private Integer expectedQuantity;

    /** 实际收货数量 */
    private Integer receivedQuantity;

    /** 上架数量 */
    private Integer shelvedQuantity;

    /** 不良品数量 */
    private Integer defectiveQuantity;

    /** 入库单价(元) */
    private BigDecimal unitPrice;

    /** 明细金额(元) */
    private BigDecimal amount;

    /** 备注 */
    private String remarks;

    /** 状态 */
    private String status;

    /** 租户ID */
    private Integer tenantId;
}
