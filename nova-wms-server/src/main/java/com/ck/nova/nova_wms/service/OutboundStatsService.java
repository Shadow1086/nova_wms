package com.ck.nova.nova_wms.service;

import com.ck.nova.nova_wms.mapper.WmsOutOrdersMapper;
import com.ck.nova.nova_wms.vo.OutboundStatsVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 出库多维统计服务（支持按月、季度、年、物资种类、物资名称）
 */
@Service
@RequiredArgsConstructor
public class OutboundStatsService {

    private static final Set<String> VALID_DIMENSIONS = Set.of(
            "MONTH", "QUARTER", "YEAR", "CATEGORY", "PRODUCT");

    private final WmsOutOrdersMapper outOrdersMapper;

    public OutboundStatsVo getOutboundStats(
            String dimension,
            String warehouseId,
            String ownerId,
            String categoryId,
            String productName,
            String startDate,
            String endDate) {
        String dim = StringUtils.hasText(dimension) ? dimension.trim().toUpperCase() : "MONTH";
        if (!VALID_DIMENSIONS.contains(dim)) {
            dim = "MONTH";
        }
        LocalDateTime start = OutboundOrderService.parseDateTime(startDate, false);
        LocalDateTime end = OutboundOrderService.parseDateTime(endDate, true);

        OutboundStatsVo summary = outOrdersMapper.selectOutboundStatsSummary(
                warehouseId, ownerId, categoryId, productName, start, end);
        List<OutboundStatsVo.StatsRowVo> rows = outOrdersMapper.selectOutboundStatsRows(
                dim, warehouseId, ownerId, categoryId, productName, start, end);

        OutboundStatsVo result = new OutboundStatsVo();
        result.setTotalQuantity(summary != null && summary.getTotalQuantity() != null ? summary.getTotalQuantity() : 0L);
        result.setTotalAmount(summary != null && summary.getTotalAmount() != null ? summary.getTotalAmount() : BigDecimal.ZERO);
        result.setOrderCount(summary != null && summary.getOrderCount() != null ? summary.getOrderCount() : 0L);
        result.setRows(rows);
        return result;
    }
}
