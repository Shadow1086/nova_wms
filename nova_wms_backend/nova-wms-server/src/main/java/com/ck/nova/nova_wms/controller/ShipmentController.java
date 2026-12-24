package com.ck.nova.nova_wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.dto.ShipmentCreateDto;
import com.ck.nova.nova_wms.service.ShipmentManageService;
import com.ck.nova.nova_wms.vo.ShipmentVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 发货包裹管理与一单多包交接接口
 */
@Tag(name = "04. 发货管理", description = "一单多包打包登记与交接实扣库存写流水")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/shipments")
public class ShipmentController {

    private final ShipmentManageService shipmentManageService;

    @Operation(summary = "分页查询发货包裹列表")
    @GetMapping
    public Result<Result.PageData<ShipmentVo>> page(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String orderId,
            @RequestParam(required = false) String status) {
        IPage<ShipmentVo> page = shipmentManageService.pageShipments(pageNo, pageSize, keyword, orderId, status);
        return Result.okPage(page.getRecords(), page.getTotal());
    }

    @Operation(summary = "创建发货包裹（支持一单多包）")
    @PostMapping
    public Result<ShipmentVo> create(@RequestBody ShipmentCreateDto dto) {
        return Result.ok(shipmentManageService.createShipment(dto));
    }

    @Operation(summary = "交接发货（实扣库存并写入 OUTBOUND 流水）")
    @PostMapping("/{id}/handover")
    public Result<ShipmentVo> handover(@PathVariable String id) {
        return Result.ok(shipmentManageService.handoverShipment(id));
    }
}
