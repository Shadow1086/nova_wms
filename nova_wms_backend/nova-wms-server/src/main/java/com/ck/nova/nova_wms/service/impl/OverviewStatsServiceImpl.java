package com.ck.nova.nova_wms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.ck.it.constant.ResultCode;
import com.ck.it.exception.BusinessException;
import com.ck.nova.nova_wms.mapper.InboundStatsMapper;
import com.ck.nova.nova_wms.service.OverviewStatsService;
import com.ck.nova.nova_wms.vo.InboundStatsVo;
import com.ck.nova.nova_wms.vo.OverviewStatsVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * 入库多维统计与总览看板 Service 实现
 */
@Service
@RequiredArgsConstructor
public class OverviewStatsServiceImpl implements OverviewStatsService {

    private static final int LOW_STOCK_THRESHOLD = 20;
    private static final int EXPIRING_DAYS = 30;
    private static final int WARNING_LIST_LIMIT = 20;
    private static final Set<String> VALID_DIMENSIONS = Set.of("MONTH", "QUARTER", "YEAR", "CATEGORY", "PRODUCT");
    private static final DateTimeFormatter SPACE_DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final InboundStatsMapper inboundStatsMapper;

    @Override
    public InboundStatsVo getInboundStats(String dimension, String warehouseId, String ownerId,
                                          String categoryId, String productName,
                                          String startDate, String endDate) {
        String dim = StrUtil.isNotBlank(dimension) ? dimension.trim().toUpperCase() : "MONTH";
        if (!VALID_DIMENSIONS.contains(dim)) {
            throw new BusinessException(ResultCode.PARAM_ERROR,
                    "不支持的统计维度: " + dimension + "，可选值: MONTH/QUARTER/YEAR/CATEGORY/PRODUCT");
        }
        LocalDateTime start = parseDateTime(startDate, false);
        LocalDateTime end = parseDateTime(endDate, true);

        List<InboundStatsVo.StatsRow> rows = inboundStatsMapper.selectInboundStatsRows(
                dim,
                StrUtil.trimToNull(warehouseId),
                StrUtil.trimToNull(ownerId),
                StrUtil.trimToNull(categoryId),
                StrUtil.trimToNull(productName),
                start,
                end
        );
        Map<String, Object> totals = inboundStatsMapper.selectInboundStatsTotals(
                StrUtil.trimToNull(warehouseId),
                StrUtil.trimToNull(ownerId),
                StrUtil.trimToNull(categoryId),
                StrUtil.trimToNull(productName),
                start,
                end
        );

        return InboundStatsVo.builder()
                .totalQuantity(toLong(totals != null ? totals.get("totalQuantity") : null))
                .totalAmount(toBigDecimal(totals != null ? totals.get("totalAmount") : null))
                .orderCount(toLong(totals != null ? totals.get("orderCount") : null))
                .rows(rows != null ? rows : List.of())
                .build();
    }

    @Override
    public OverviewStatsVo getOverviewStats() {
        LocalDate today = LocalDate.now();
        LocalDate expiringDeadline = today.plusDays(EXPIRING_DAYS);

        Map<String, Object> inv = inboundStatsMapper.selectInventoryOverview(
                today, expiringDeadline, LOW_STOCK_THRESHOLD);
        Long totalSkuCount = inboundStatsMapper.selectTotalSkuCount();
        BigDecimal totalInboundAmount = inboundStatsMapper.selectTotalInboundAmount();
        BigDecimal totalOutboundAmount = inboundStatsMapper.selectTotalOutboundAmount();
        Long pendingOutboundCount = inboundStatsMapper.selectPendingOutboundCount();

        // 合并入库和出库月度趋势，保留最近 12 个月
        Map<String, OverviewStatsVo.MonthlyTrendItem> trendMap = new TreeMap<>();
        for (Map<String, Object> row : inboundStatsMapper.selectMonthlyInboundTrend()) {
            String month = row.get("month") != null ? row.get("month").toString() : null;
            if (month == null) {
                continue;
            }
            trendMap.put(month, OverviewStatsVo.MonthlyTrendItem.builder()
                    .month(month)
                    .inboundQty(toLong(row.get("qty")))
                    .inboundAmount(toBigDecimal(row.get("amount")))
                    .outboundQty(0L)
                    .outboundAmount(BigDecimal.ZERO)
                    .build());
        }
        for (Map<String, Object> row : inboundStatsMapper.selectMonthlyOutboundTrend()) {
            String month = row.get("month") != null ? row.get("month").toString() : null;
            if (month == null) {
                continue;
            }
            OverviewStatsVo.MonthlyTrendItem item = trendMap.computeIfAbsent(month,
                    m -> OverviewStatsVo.MonthlyTrendItem.builder()
                            .month(m)
                            .inboundQty(0L)
                            .inboundAmount(BigDecimal.ZERO)
                            .outboundQty(0L)
                            .outboundAmount(BigDecimal.ZERO)
                            .build());
            item.setOutboundQty(toLong(row.get("qty")));
            item.setOutboundAmount(toBigDecimal(row.get("amount")));
        }
        List<OverviewStatsVo.MonthlyTrendItem> allTrends = new ArrayList<>(trendMap.values());
        List<OverviewStatsVo.MonthlyTrendItem> recentTrends = allTrends.size() > 12
                ? allTrends.subList(allTrends.size() - 12, allTrends.size())
                : allTrends;

        List<OverviewStatsVo.WarningItem> warningList = inboundStatsMapper.selectWarningList(
                today, expiringDeadline, LOW_STOCK_THRESHOLD, WARNING_LIST_LIMIT);

        return OverviewStatsVo.builder()
                .totalSkuCount(totalSkuCount != null ? totalSkuCount : 0L)
                .totalStockQuantity(toLong(inv != null ? inv.get("totalStockQuantity") : null))
                .totalAvailableQuantity(toLong(inv != null ? inv.get("totalAvailableQuantity") : null))
                .totalInventoryAmount(toBigDecimal(inv != null ? inv.get("totalInventoryAmount") : null))
                .lowStockCount(toLong(inv != null ? inv.get("lowStockCount") : null))
                .expiringCount(toLong(inv != null ? inv.get("expiringCount") : null))
                .expiredCount(toLong(inv != null ? inv.get("expiredCount") : null))
                .totalInboundAmount(totalInboundAmount != null ? totalInboundAmount : BigDecimal.ZERO)
                .totalOutboundAmount(totalOutboundAmount != null ? totalOutboundAmount : BigDecimal.ZERO)
                .pendingOutboundCount(pendingOutboundCount != null ? pendingOutboundCount : 0L)
                .monthlyTrend(recentTrends)
                .warningList(warningList != null ? warningList : List.of())
                .build();
    }

    private LocalDateTime parseDateTime(String raw, boolean endOfDay) {
        if (StrUtil.isBlank(raw)) {
            return null;
        }
        String text = raw.trim();
        try {
            if (text.length() == 10) {
                LocalDate date = LocalDate.parse(text);
                return endOfDay ? date.atTime(LocalTime.MAX) : date.atStartOfDay();
            }
            if (text.contains("T")) {
                return LocalDateTime.parse(text);
            }
            return LocalDateTime.parse(text, SPACE_DATETIME);
        } catch (DateTimeParseException ex) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "日期格式不正确: " + raw);
        }
    }

    private long toLong(Object val) {
        if (val == null) {
            return 0L;
        }
        if (val instanceof Number num) {
            return num.longValue();
        }
        return Long.parseLong(val.toString());
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) {
            return BigDecimal.ZERO;
        }
        if (val instanceof BigDecimal bd) {
            return bd;
        }
        return new BigDecimal(val.toString());
    }
}
