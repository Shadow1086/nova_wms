package com.ck.nova.nova_wms.service;

import com.ck.nova.nova_wms.vo.InboundStatsVo;
import com.ck.nova.nova_wms.vo.OverviewStatsVo;

/**
 * 入库多维统计与总览看板 Service
 */
public interface OverviewStatsService {

    InboundStatsVo getInboundStats(String dimension, String warehouseId, String ownerId,
                                   String categoryId, String productName,
                                   String startDate, String endDate);

    OverviewStatsVo getOverviewStats();
}
