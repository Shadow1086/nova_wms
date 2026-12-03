package com.ck.nova.nova_wms.dto;

import lombok.Data;

import java.util.List;

/**
 * 波次创建请求参数
 */
@Data
public class WaveCreateDto {

    /** 仓库ID */
    private String warehouseId;

    /** 纳入波次的出库单ID列表 */
    private List<String> orderIds;

    /** 波次策略 */
    private String waveRuleId;

    /** 备注 */
    private String remark;
}
