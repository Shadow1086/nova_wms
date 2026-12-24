package com.ck.nova.nova_wms.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 出库多维统计结果视图对象
 */
@Data
public class OutboundStatsVo {

    /** 总出库数量 */
    private Long totalQuantity;

    /** 总出库金额(元) */
    private BigDecimal totalAmount;

    /** 出库单据数 */
    private Long orderCount;

    /** 维度分组统计明细 */
    private List<StatsRowVo> rows;

    @Data
    public static class StatsRowVo {
        /** 维度名称（如 2025-09、2025-Q3、2025、分类名、商品名） */
        private String label;

        /** 维度编码（时间维度同 label，分类/商品为对应编码） */
        private String code;

        /** 出库数量 */
        private Long quantity;

        /** 出库金额(元) */
        private BigDecimal amount;

        /** 单据数 */
        private Long orderCount;
    }
}
