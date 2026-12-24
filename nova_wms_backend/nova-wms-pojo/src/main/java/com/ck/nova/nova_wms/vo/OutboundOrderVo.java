package com.ck.nova.nova_wms.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 出库单分页列表视图对象
 */
@Data
public class OutboundOrderVo {

    private String id;
    private String orderNo;
    private String orderType;
    private String orderSource;
    private String orderSourceNo;
    private String warehouseId;
    private String warehouseName;
    private String ownerId;
    private String ownerName;
    private String consignee;
    private String contact;
    private String shippingAddress;
    private LocalDateTime expectedShipTime;
    private LocalDateTime actualShipTime;
    private Integer totalQuantity;
    private Integer totalSku;
    private BigDecimal totalAmount;
    private String waveId;
    private String waveNo;
    private String status;
    private String remark;
    private String createBy;
    private LocalDateTime createTime;
}
