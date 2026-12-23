package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.service.WmsInventoryService;
import com.ck.nova.nova_wms.vo.InventoryVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 实时库存查询接口
 */
@Tag(name = "06. 实时库存查询", description = "基于数据库视图 v_inventory_overview 查询在库/已分配/可用库存与效期预警")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inventory")
public class InventoryController {

    private final WmsInventoryService wmsInventoryService;

    @Operation(summary = "分页查询实时库存与预警状态")
    @GetMapping
    public Result<Result.PageData<InventoryVo>> page(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String ownerId,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String warningType) {
        return Result.ok(wmsInventoryService.pageInventory(
                pageNo, pageSize, warehouseId, ownerId, categoryId, keyword, warningType));
    }
}
