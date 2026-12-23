package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.dto.InboundConfirmDto;
import com.ck.nova.nova_wms.dto.InboundOrderSaveDto;
import com.ck.nova.nova_wms.service.InboundOrderService;
import com.ck.nova.nova_wms.vo.InboundOrderDetailVo;
import com.ck.nova.nova_wms.vo.InboundOrderVo;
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
 * 精简入库单管理接口
 */
@Tag(name = "05. 入库单管理", description = "精简入库单增删改查与一键确认入库")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inbound/orders")
public class InboundController {

    private final InboundOrderService inboundOrderService;

    @Operation(summary = "分页查询入库单")
    @GetMapping
    public Result<Result.PageData<InboundOrderVo>> page(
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
        return Result.ok(inboundOrderService.pageOrders(
                pageNo, pageSize, keyword, warehouseId, ownerId,
                categoryId, productName, status, startTime, endTime));
    }

    @Operation(summary = "查询入库单详情")
    @GetMapping("/{id}")
    public Result<InboundOrderDetailVo> detail(@PathVariable String id) {
        return Result.ok(inboundOrderService.getOrderDetail(id));
    }

    @Operation(summary = "新建入库单")
    @PostMapping
    public Result<InboundOrderDetailVo> create(@RequestBody InboundOrderSaveDto dto) {
        return Result.ok(inboundOrderService.createOrder(dto));
    }

    @Operation(summary = "编辑入库单")
    @PutMapping("/{id}")
    public Result<InboundOrderDetailVo> update(@PathVariable String id, @RequestBody InboundOrderSaveDto dto) {
        return Result.ok(inboundOrderService.updateOrder(id, dto));
    }

    @Operation(summary = "删除未入库单据")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        inboundOrderService.deleteOrder(id);
        return Result.ok();
    }

    @Operation(summary = "确认入库（增加在库与可用库存并写 INBOUND 流水）")
    @PostMapping("/{id}/confirm")
    public Result<InboundOrderDetailVo> confirm(
            @PathVariable String id,
            @RequestBody(required = false) InboundConfirmDto dto) {
        return Result.ok(inboundOrderService.confirmOrder(id, dto));
    }
}
