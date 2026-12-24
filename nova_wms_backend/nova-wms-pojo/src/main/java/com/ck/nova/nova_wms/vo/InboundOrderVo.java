package com.ck.nova.nova_wms.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 入库单列表视图对象
 */
@Data
public class InboundOrderVo {

    private String id;
    private String orderNumber;
    private String orderType;
    private String sourceNumber;
    private String warehouseId;
    private String warehouseName;
    private String ownerId;
    private String ownerName;
    private LocalDateTime expectedArrivalTime;
    private String status;
    private Integer totalExpectedQuantity;
    private Integer totalReceivedQuantity;
    private BigDecimal totalAmount;
    private String remarks;
    private String createBy;
    private LocalDateTime createTime;
}
