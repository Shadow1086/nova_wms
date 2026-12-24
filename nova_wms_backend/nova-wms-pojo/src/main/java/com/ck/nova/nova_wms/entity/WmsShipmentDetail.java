package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发货包裹商品明细实体，对应表 wms_shipment_detail
 */
@Data
@TableName("wms_shipment_detail")
public class WmsShipmentDetail {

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

    /** 包裹ID */
    private String shipmentId;

    /** 出库单ID */
    private String orderId;

    /** 出库单明细ID */
    private String orderItemId;

    /** 商品ID */
    private String skuId;

    /** 数量 */
    private Integer quantity;

    /** 租户ID */
    private Integer tenantId;
}
