package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.service.WmsInventoryTransService;
import com.ck.nova.nova_wms.vo.InventoryTransVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 库存流水查询接口
 */
@Tag(name = "07. 库存流水追溯", description = "按关联单号、SKU、批次与库位查询出入库流水账")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inventory-trans")
public class InventoryTransController {

    private final WmsInventoryTransService wmsInventoryTransService;

    @Operation(summary = "分页查询库存流水记录")
    @GetMapping
    public Result<Result.PageData<InventoryTransVo>> page(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String referenceNumber,
            @RequestParam(required = false) String productId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String transactionType,
            @RequestParam(required = false) String batchNumber,
            @RequestParam(required = false) String locationCode,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        return Result.ok(wmsInventoryTransService.pageTrans(
                pageNo, pageSize, referenceNumber, productId, keyword, transactionType,
                batchNumber, locationCode, startTime, endTime));
    }
}
