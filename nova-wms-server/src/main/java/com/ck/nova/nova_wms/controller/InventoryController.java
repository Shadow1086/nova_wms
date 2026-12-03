package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.service.WmsInventoryService;
import com.ck.nova.nova_wms.vo.InventoryVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 实时库存查询接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inventory")
public class InventoryController {

    private final WmsInventoryService wmsInventoryService;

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
