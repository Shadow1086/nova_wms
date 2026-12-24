package com.ck.nova.nova_wms.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 库存流水视图对象（附带商品名称与商品编码）
 */
@Data
public class InventoryTransVo {

    private String id;
    private String productId;
    private String productName;
    private String productCode;
    private String locationCode;
    private String containerCode;
    private Integer changeQuantity;
    private String transactionType;
    private String referenceNumber;
    private String batchNumber;
    private String remarks;
    private LocalDateTime transactionTime;
    private String createBy;
}
