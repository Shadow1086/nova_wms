package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.service.OverviewStatsService;
import com.ck.nova.nova_wms.vo.InboundStatsVo;
import com.ck.nova.nova_wms.vo.OverviewStatsVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 入库多维统计与总览看板接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stats")
public class OverviewStatsController {

    private final OverviewStatsService overviewStatsService;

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

    @GetMapping("/overview")
    public Result<OverviewStatsVo> overview() {
        return Result.ok(overviewStatsService.getOverviewStats());
    }
}
