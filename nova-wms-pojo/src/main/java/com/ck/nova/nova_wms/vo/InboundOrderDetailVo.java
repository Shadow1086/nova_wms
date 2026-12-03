package com.ck.nova.nova_wms.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 入库单详情视图对象（含明细列表）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InboundOrderDetailVo extends InboundOrderVo {

    private List<InboundOrderItemVo> items;
}
