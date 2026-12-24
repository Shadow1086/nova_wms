package com.ck.nova.nova_wms.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 出库单详情视图对象（含明细、分配记录、发货包裹）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OutboundOrderDetailVo extends OutboundOrderVo {

    /** 商品明细 */
    private List<OrderItemVo> items;

    /** FEFO 库存分配明细 */
    private List<AllocationVo> allocations;

    /** 关联发货包裹 */
    private List<OrderShipmentVo> shipments;

    @Data
    public static class OrderItemVo {
        private String id;
        private String skuId;
        private String productCode;
        private String productName;
        private String productSpec;
        private String unit;
        private String categoryName;
        private Integer expectedQuantity;
        private Integer allocatedQuantity;
        private Integer pickedQuantity;
        private Integer packedQuantity;
        private BigDecimal unitPrice;
        private BigDecimal amount;
        private String batchNumber;
        private LocalDate expiryDate;
        private String status;
    }

    @Data
    public static class AllocationVo {
        private String id;
        private String orderItemId;
        private String skuId;
        private String productCode;
        private String productName;
        private String locationCode;
        private String batchNumber;
        private Integer allocatedQuantity;
        private Integer pickedQuantity;
        private String inventoryId;
        private String status;
    }

    @Data
    public static class OrderShipmentVo {
        private String id;
        private String shipmentNo;
        private String trackingNo;
        private String carrierId;
        private String status;
        private LocalDateTime actualDeparture;
        private List<ShipmentItemVo> items;
    }

    @Data
    public static class ShipmentItemVo {
        private String skuId;
        private String productCode;
        private String productName;
        private Integer quantity;
    }
}
