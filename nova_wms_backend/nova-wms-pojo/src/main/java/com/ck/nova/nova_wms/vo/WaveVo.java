package com.ck.nova.nova_wms.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 波次列表视图对象
 */
@Data
public class WaveVo {

    private String id;
    private String waveNo;
    private String warehouseId;
    private String warehouseName;
    private String waveRuleId;
    private Integer totalOrders;
    private Integer totalItems;
    private Integer totalSkus;
    private Integer pickedQuantity;
    private String status;
    private String remark;
    private String createBy;
    private LocalDateTime createTime;
}
