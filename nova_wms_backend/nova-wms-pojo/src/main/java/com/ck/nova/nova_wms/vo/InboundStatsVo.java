package com.ck.nova.nova_wms.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 入库多维统计视图对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InboundStatsVo {

    private Long totalQuantity;
    private BigDecimal totalAmount;
    private Long orderCount;
    private List<StatsRow> rows;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatsRow {
        private String label;
        private String code;
        private Long quantity;
        private BigDecimal amount;
        private Long orderCount;
    }
}
