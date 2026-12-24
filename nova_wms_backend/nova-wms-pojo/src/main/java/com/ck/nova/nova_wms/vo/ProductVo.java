package com.ck.nova.nova_wms.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 物资信息视图对象（附带类别名称与货主名称）
 */
@Data
public class ProductVo {

    private String id;
    private String createBy;
    private LocalDateTime createTime;
    private String updateBy;
    private LocalDateTime updateTime;
    private String productName;
    private String ownerId;
    private String ownerName;
    private String productCode;
    private String productBarcode;
    private Double width;
    private Double length;
    private Double height;
    private Double volume;
    private Double grossWeight;
    private Double netWeight;
    private String categoryId;
    private String categoryName;
    private String packagingSpec;
    private Integer maintenanceCycle;
    private Integer shelfLife;
    private String unit;
    private BigDecimal unitPrice;
    private Integer isExpiryControlled;
    private String status;
    private String supplierBarcode;
    private String productBatch;
    private String productSpec;
    private String productBrand;
}
