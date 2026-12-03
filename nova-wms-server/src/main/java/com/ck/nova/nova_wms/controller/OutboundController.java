package com.ck.nova.nova_wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.dto.OutboundOrderSaveDto;
import com.ck.nova.nova_wms.service.OutboundOrderService;
import com.ck.nova.nova_wms.vo.OutboundOrderDetailVo;
import com.ck.nova.nova_wms.vo.OutboundOrderVo;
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
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/outbound/orders")
public class OutboundController {

    private final OutboundOrderService outboundOrderService;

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

    @GetMapping("/{id}")
    public Result<OutboundOrderDetailVo> detail(@PathVariable String id) {
        return Result.ok(outboundOrderService.getOrderDetail(id));
    }

    @PostMapping
    public Result<OutboundOrderDetailVo> create(@RequestBody OutboundOrderSaveDto dto) {
        return Result.ok(outboundOrderService.createOrder(dto));
    }

    @PutMapping("/{id}")
    public Result<OutboundOrderDetailVo> update(@PathVariable String id, @RequestBody OutboundOrderSaveDto dto) {
        return Result.ok(outboundOrderService.updateOrder(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        outboundOrderService.deleteOrder(id);
        return Result.ok();
    }

    @PostMapping("/{id}/allocate")
    public Result<OutboundOrderDetailVo> allocate(@PathVariable String id) {
        return Result.ok(outboundOrderService.allocateOrder(id));
    }

    @PostMapping("/{id}/cancel")
    public Result<OutboundOrderDetailVo> cancel(@PathVariable String id) {
        return Result.ok(outboundOrderService.cancelOrder(id));
    }
}
