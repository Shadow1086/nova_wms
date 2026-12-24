package com.ck.nova.nova_wms.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 入库单明细视图对象
 */
@Data
public class InboundOrderItemVo {

    private String id;
    private String productId;
    private String productCode;
    private String productName;
    private String productSpec;
    private String unit;
    private String categoryName;
    private Integer expectedQuantity;
    private Integer receivedQuantity;
    private BigDecimal unitPrice;
    private BigDecimal amount;
    private String remarks;
    private String status;
}
