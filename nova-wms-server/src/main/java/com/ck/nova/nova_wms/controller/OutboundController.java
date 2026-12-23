package com.ck.nova.nova_wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.dto.OutboundOrderSaveDto;
import com.ck.nova.nova_wms.service.OutboundOrderService;
import com.ck.nova.nova_wms.vo.OutboundOrderDetailVo;
import com.ck.nova.nova_wms.vo.OutboundOrderVo;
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

/**
 * 出库单管理与 FEFO 库存分配接口
 */
@Tag(name = "02. 出库单管理", description = "出库单增删改查、防超卖校验、FEFO 库存分配与取消释放")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/outbound/orders")
public class OutboundController {

    private final OutboundOrderService outboundOrderService;

    @Operation(summary = "分页查询出库单")
    @GetMapping
    public Result<Result.PageData<OutboundOrderVo>> page(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String ownerId,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        IPage<OutboundOrderVo> page = outboundOrderService.pageOrders(
                pageNo, pageSize, keyword, warehouseId, ownerId, categoryId, productName, status, startTime, endTime);
        return Result.okPage(page.getRecords(), page.getTotal());
    }

    @Operation(summary = "查询出库单详情（含明细、分配记录与包裹）")
    @GetMapping("/{id}")
    public Result<OutboundOrderDetailVo> detail(@PathVariable String id) {
        return Result.ok(outboundOrderService.getOrderDetail(id));
    }

    @Operation(summary = "新建出库单", description = "自动校验可用库存，不足时禁止出库")
    @PostMapping
    public Result<OutboundOrderDetailVo> create(@RequestBody OutboundOrderSaveDto dto) {
        return Result.ok(outboundOrderService.createOrder(dto));
    }

    @Operation(summary = "编辑待分配出库单")
    @PutMapping("/{id}")
    public Result<OutboundOrderDetailVo> update(@PathVariable String id, @RequestBody OutboundOrderSaveDto dto) {
        return Result.ok(outboundOrderService.updateOrder(id, dto));
    }

    @Operation(summary = "删除待分配出库单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        outboundOrderService.deleteOrder(id);
        return Result.ok();
    }

    @Operation(summary = "分配库存（FEFO 效期优先 + 行锁防超卖）")
    @PostMapping("/{id}/allocate")
    public Result<OutboundOrderDetailVo> allocate(@PathVariable String id) {
        return Result.ok(outboundOrderService.allocateOrder(id));
    }

    @Operation(summary = "取消出库单并释放库存占用")
    @PostMapping("/{id}/cancel")
    public Result<OutboundOrderDetailVo> cancel(@PathVariable String id) {
        return Result.ok(outboundOrderService.cancelOrder(id));
    }
}
