package com.ck.nova.nova_wms.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 波次详情视图对象（含关联出库单与 SKU 拣货汇总）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WaveDetailVo extends WaveVo {

    /** 波次内出库单列表 */
    private List<WaveOrderVo> orders;

    /** 按库位/SKU/批次汇总的拣货任务 */
    private List<WaveSummaryVo> summaries;

    @Data
    public static class WaveOrderVo {
        private String id;
        private String orderNo;
        private String ownerName;
        private Integer totalQuantity;
        private String status;
    }

    @Data
    public static class WaveSummaryVo {
        private String id;
        private String skuId;
        private String productCode;
        private String productName;
        private String locationCode;
        private String batchNumber;
        private Integer allocatedQuantity;
        private Integer pickedQuantity;
        private Integer shortQuantity;
        private String status;
    }
}
