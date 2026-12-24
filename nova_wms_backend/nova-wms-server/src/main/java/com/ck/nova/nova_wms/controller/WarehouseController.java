package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.entity.WmsWarehouses;
import com.ck.nova.nova_wms.service.WmsWarehousesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 仓库管理接口
 */
@Tag(name = "10. 仓库管理", description = "多仓库基础档案维护")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/warehouses")
public class WarehouseController {

    private final WmsWarehousesService wmsWarehousesService;

    @Operation(summary = "分页查询仓库列表")
    @GetMapping
    public Result<Result.PageData<WmsWarehouses>> page(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return Result.ok(wmsWarehousesService.pageWarehouses(pageNo, pageSize, keyword, status));
    }

    @Operation(summary = "获取仓库下拉选项")
    @GetMapping("/options")
    public Result<List<WmsWarehouses>> options(@RequestParam(required = false) String status) {
        return Result.ok(wmsWarehousesService.listOptions(status));
    }

    @Operation(summary = "新建仓库")
    @PostMapping
    public Result<WmsWarehouses> create(@RequestBody WmsWarehouses warehouse) {
        return Result.ok(wmsWarehousesService.createWarehouse(warehouse));
    }

    @Operation(summary = "编辑仓库")
    @PutMapping("/{id}")
    public Result<WmsWarehouses> update(@PathVariable String id, @RequestBody WmsWarehouses warehouse) {
        return Result.ok(wmsWarehousesService.updateWarehouse(id, warehouse));
    }

    @Operation(summary = "删除仓库")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        wmsWarehousesService.deleteWarehouse(id);
        return Result.ok();
    }
}
