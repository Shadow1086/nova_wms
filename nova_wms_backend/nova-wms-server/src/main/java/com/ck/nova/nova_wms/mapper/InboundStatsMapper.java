package com.ck.nova.nova_wms.mapper;

import com.ck.nova.nova_wms.vo.InboundStatsVo;
import com.ck.nova.nova_wms.vo.OverviewStatsVo;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 入库多维统计与总览看板 Mapper
 */
public interface InboundStatsMapper {

    List<InboundStatsVo.StatsRow> selectInboundStatsRows(
            @Param("dimension") String dimension,
            @Param("warehouseId") String warehouseId,
            @Param("ownerId") String ownerId,
            @Param("categoryId") String categoryId,
            @Param("productName") String productName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    Map<String, Object> selectInboundStatsTotals(
            @Param("warehouseId") String warehouseId,
            @Param("ownerId") String ownerId,
            @Param("categoryId") String categoryId,
            @Param("productName") String productName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    Map<String, Object> selectInventoryOverview(
            @Param("today") LocalDate today,
            @Param("expiringDeadline") LocalDate expiringDeadline,
            @Param("lowStockThreshold") int lowStockThreshold);

    Long selectTotalSkuCount();

    BigDecimal selectTotalInboundAmount();

    BigDecimal selectTotalOutboundAmount();

    Long selectPendingOutboundCount();

    List<Map<String, Object>> selectMonthlyInboundTrend();

    List<Map<String, Object>> selectMonthlyOutboundTrend();

    List<OverviewStatsVo.WarningItem> selectWarningList(
            @Param("today") LocalDate today,
            @Param("expiringDeadline") LocalDate expiringDeadline,
            @Param("lowStockThreshold") int lowStockThreshold,
            @Param("limit") int limit);
}
