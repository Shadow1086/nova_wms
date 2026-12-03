package com.ck.nova.nova_wms.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 实时库存查询视图对象（关联物资、类别、仓库、货主及预警标记）
 */
@Data
public class InventoryVo {

    private String id;
    private String productId;
    private String productName;
    private String productCode;
    private String productBarcode;
    private String unit;
    private BigDecimal unitPrice;
    private String categoryId;
    private String categoryName;
    private String warehouseId;
    private String warehouseName;
    private String ownerId;
    private String ownerName;
    private String locationCode;
    private String containerCode;
    private String batchNumber;
    private Integer stockQuantity;
    private Integer allocatedQuantity;
    private Integer availableQuantity;
    private LocalDateTime stockInTime;
    private LocalDate expiryDate;
    private String isSellable;
    /** 预警标签：EXPIRED / EXPIRING / LOW_STOCK / NORMAL */
    private String warningTag;
}
