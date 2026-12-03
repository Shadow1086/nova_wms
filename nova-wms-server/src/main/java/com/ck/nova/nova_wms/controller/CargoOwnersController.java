package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.dto.CargoOwnerFetchDto;
import com.ck.nova.nova_wms.entity.WmsCargoOwners;
import com.ck.nova.nova_wms.service.WmsCargoOwnersService;
import com.ck.nova.nova_wms.vo.CargoOwnerFetchVo;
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
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cargo-owners")
public class CargoOwnersController {

    private final WmsCargoOwnersService wmsCargoOwnersService;

    @GetMapping
    public ResponseEntity<Result<Result.PageData<CargoOwnerFetchVo>>> fetchCargoOwner(
            CargoOwnerFetchDto dto) {
        return ResponseEntity.ok(this.wmsCargoOwnersService.fetchCargoOwner(dto));
    }

    @GetMapping("/options")
    public Result<List<CargoOwnerFetchVo>> options(@RequestParam(required = false) String status) {
        return Result.ok(this.wmsCargoOwnersService.listOptions(status));
    }

    @PostMapping
    public Result<WmsCargoOwners> create(@RequestBody WmsCargoOwners owner) {
        return Result.ok(this.wmsCargoOwnersService.createCargoOwner(owner));
    }

    @PutMapping("/{id}")
    public Result<WmsCargoOwners> update(@PathVariable String id, @RequestBody WmsCargoOwners owner) {
        return Result.ok(this.wmsCargoOwnersService.updateCargoOwner(id, owner));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        this.wmsCargoOwnersService.deleteCargoOwner(id);
        return Result.ok();
    }
}
