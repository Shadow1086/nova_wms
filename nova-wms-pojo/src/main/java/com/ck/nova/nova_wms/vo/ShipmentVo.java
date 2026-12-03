package com.ck.nova.nova_wms.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 发货包裹视图对象（含箱内商品明细）
 */
@Data
public class ShipmentVo {

    private String id;
    private String shipmentNo;
    private String orderId;
    private String orderNo;
    private String waveId;
    private String shipmentType;
    private String carrierId;
    private String trackingNo;
    private Integer packageCount;
    private String toAddress;
    private String contact;
    private LocalDateTime actualDeparture;
    private String status;
    private String packerId;
    private String shipperId;
    private LocalDateTime createTime;
    private List<OutboundOrderDetailVo.ShipmentItemVo> items;
}
