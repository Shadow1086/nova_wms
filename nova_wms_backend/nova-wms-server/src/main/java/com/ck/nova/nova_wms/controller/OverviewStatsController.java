package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.service.OverviewStatsService;
import com.ck.nova.nova_wms.vo.InboundStatsVo;
import com.ck.nova.nova_wms.vo.OverviewStatsVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 入库多维统计与总览看板接口
 */
@Tag(name = "09. 入库统计与总览看板", description = "入库五维数量金额统计与系统总览看板 KPI")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stats")
public class OverviewStatsController {

    private final OverviewStatsService overviewStatsService;

    @Operation(summary = "入库五维数量与金额统计")
    @GetMapping("/inbound")
    public Result<InboundStatsVo> inboundStats(
            @RequestParam(defaultValue = "MONTH") String dimension,
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String ownerId,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.ok(overviewStatsService.getInboundStats(
                dimension, warehouseId, ownerId, categoryId, productName, startDate, endDate));
    }

    @Operation(summary = "获取总览看板统计数据")
    @GetMapping("/overview")
    public Result<OverviewStatsVo> overview() {
        return Result.ok(overviewStatsService.getOverviewStats());
    }
}
