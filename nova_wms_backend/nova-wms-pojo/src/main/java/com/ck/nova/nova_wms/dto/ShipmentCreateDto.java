package com.ck.nova.nova_wms.dto;

import lombok.Data;

import java.util.List;

/**
 * 发货包裹创建请求参数（支持一单多包）
 */
@Data
public class ShipmentCreateDto {

    /** 出库单ID */
    private String orderId;

    /** 承运商ID/编码 */
    private String carrierId;

    /** 物流运单号 */
    private String trackingNo;

    /** 包裹类型 */
    private String shipmentType;

    /** 收货地址 */
    private String toAddress;

    /** 联系方式 */
    private String contact;

    /** 包裹内商品明细 */
    private List<ShipmentCreateItemDto> items;

    @Data
    public static class ShipmentCreateItemDto {
        /** 出库单明细ID */
        private String orderItemId;

        /** 商品ID */
        private String skuId;

        /** 装入本包裹数量 */
        private Integer quantity;
    }
}
