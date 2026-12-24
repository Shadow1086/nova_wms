package com.ck.nova.nova_wms.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 仓储总览看板视图对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OverviewStatsVo {

    private Long totalSkuCount;
    private Long totalStockQuantity;
    private Long totalAvailableQuantity;
    private BigDecimal totalInventoryAmount;
    private Long lowStockCount;
    private Long expiringCount;
    private Long expiredCount;
    private BigDecimal totalInboundAmount;
    private BigDecimal totalOutboundAmount;
    private Long pendingOutboundCount;
    private List<MonthlyTrendItem> monthlyTrend;
    private List<WarningItem> warningList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyTrendItem {
        private String month;
        private Long inboundQty;
        private BigDecimal inboundAmount;
        private Long outboundQty;
        private BigDecimal outboundAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WarningItem {
        private String productName;
        private String productCode;
        private String warehouseName;
        private String locationCode;
        private String batchNumber;
        private Integer availableQuantity;
        private LocalDate expiryDate;
        private String warningTag;
    }
}
