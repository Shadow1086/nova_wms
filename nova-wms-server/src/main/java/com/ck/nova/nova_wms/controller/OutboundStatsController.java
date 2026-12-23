package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.service.OutboundStatsService;
import com.ck.nova.nova_wms.vo.OutboundStatsVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 出库多维统计接口
 */
@Tag(name = "08. 出库多维统计", description = "按月/季度/年/物资种类/物资名称统计出库数量与金额（调用存储过程 sp_outbound_summary）")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stats/outbound")
public class OutboundStatsController {

    private final OutboundStatsService outboundStatsService;

    @Operation(summary = "出库五维数量与金额统计")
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
