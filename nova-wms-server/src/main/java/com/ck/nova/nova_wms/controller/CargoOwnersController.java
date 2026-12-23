package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.dto.CargoOwnerFetchDto;
import com.ck.nova.nova_wms.entity.WmsCargoOwners;
import com.ck.nova.nova_wms.service.WmsCargoOwnersService;
import com.ck.nova.nova_wms.vo.CargoOwnerFetchVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
 * 货主管理接口
 */
@Tag(name = "13. 货主管理", description = "货主档案维护")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cargo-owners")
public class CargoOwnersController {

    private final WmsCargoOwnersService wmsCargoOwnersService;

    @Operation(summary = "分页查询货主列表")
    @GetMapping
    public ResponseEntity<Result<Result.PageData<CargoOwnerFetchVo>>> fetchCargoOwner(
            CargoOwnerFetchDto dto) {
        return ResponseEntity.ok(this.wmsCargoOwnersService.fetchCargoOwner(dto));
    }

    @Operation(summary = "获取货主下拉选项")
    @GetMapping("/options")
    public Result<List<CargoOwnerFetchVo>> options(@RequestParam(required = false) String status) {
        return Result.ok(this.wmsCargoOwnersService.listOptions(status));
    }

    @Operation(summary = "新建货主")
    @PostMapping
    public Result<WmsCargoOwners> create(@RequestBody WmsCargoOwners owner) {
        return Result.ok(this.wmsCargoOwnersService.createCargoOwner(owner));
    }

    @Operation(summary = "编辑货主")
    @PutMapping("/{id}")
    public Result<WmsCargoOwners> update(@PathVariable String id, @RequestBody WmsCargoOwners owner) {
        return Result.ok(this.wmsCargoOwnersService.updateCargoOwner(id, owner));
    }

    @Operation(summary = "删除货主")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        this.wmsCargoOwnersService.deleteCargoOwner(id);
        return Result.ok();
    }
}
