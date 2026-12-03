package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.service.OutboundStatsService;
import com.ck.nova.nova_wms.vo.OutboundStatsVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 出库多维统计接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stats/outbound")
public class OutboundStatsController {

    private final OutboundStatsService outboundStatsService;

    @GetMapping
    public Result<OutboundStatsVo> stats(
            @RequestParam(defaultValue = "MONTH") String dimension,
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String ownerId,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.ok(outboundStatsService.getOutboundStats(
                dimension, warehouseId, ownerId, categoryId, productName, startDate, endDate));
    }
}
