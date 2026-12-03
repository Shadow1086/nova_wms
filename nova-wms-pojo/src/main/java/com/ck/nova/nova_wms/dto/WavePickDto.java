package com.ck.nova.nova_wms.dto;

import lombok.Data;

import java.util.List;

/**
 * 波次拣货/短拣确认请求参数
 */
@Data
public class WavePickDto {

    /** 拣货汇总明细列表 */
    private List<WavePickItemDto> items;

    @Data
    public static class WavePickItemDto {
        /** 波次SKU汇总ID */
        private String summaryId;

        /** 实际拣货数量 */
        private Integer pickedQuantity;

        /** 短拣原因（实拣小于应拣时填写） */
        private String shortReason;
    }
}
