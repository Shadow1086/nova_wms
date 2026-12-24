package com.ck.nova.nova_wms.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 新建/编辑入库单请求参数
 */
@Data
public class InboundOrderSaveDto {

    private String warehouseId;
    private String ownerId;
    private String orderType;
    private String sourceNumber;
    private LocalDateTime expectedArrivalTime;
    private String remarks;
    private List<InboundItemDto> items;

    @Data
    public static class InboundItemDto {
        private String productId;
        private Integer expectedQuantity;
        private BigDecimal unitPrice;
        private String remarks;
    }
}
