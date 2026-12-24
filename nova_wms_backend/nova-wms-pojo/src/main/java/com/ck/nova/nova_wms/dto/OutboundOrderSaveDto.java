package com.ck.nova.nova_wms.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 出库单新增与编辑请求参数
 */
@Data
public class OutboundOrderSaveDto {

    /** 仓库ID */
    private String warehouseId;

    /** 货主ID */
    private String ownerId;

    /** 出库类型 */
    private String orderType;

    /** 订单来源 */
    private String orderSource;

    /** 来源单号 */
    private String orderSourceNo;

    /** 收货人 */
    private String consignee;

    /** 联系方式 */
    private String contact;

    /** 收货地址 */
    private String shippingAddress;

    /** 预计发货时间（支持 yyyy-MM-dd HH:mm:ss、ISO-8601、yyyy-MM-dd） */
    private String expectedShipTime;

    /** 备注 */
    private String remark;

    /** 出库商品明细 */
    private List<OutboundOrderItemDto> items;

    @Data
    public static class OutboundOrderItemDto {
        /** 商品ID */
        private String skuId;

        /** 预期出库数量 */
        private Integer expectedQuantity;

        /** 出库单价(元)，为空时自动取商品参考单价 */
        private BigDecimal unitPrice;
    }
}
