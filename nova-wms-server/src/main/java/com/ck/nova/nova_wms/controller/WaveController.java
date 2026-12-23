package com.ck.nova.nova_wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.dto.WaveCreateDto;
import com.ck.nova.nova_wms.dto.WavePickDto;
import com.ck.nova.nova_wms.service.WaveManageService;
import com.ck.nova.nova_wms.vo.WaveDetailVo;
import com.ck.nova.nova_wms.vo.WaveVo;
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
 * 波次管理与短拣接口
 */
@Tag(name = "03. 波次拣货", description = "多单组波、SKU 汇总拣货与短拣差异处理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/waves")
public class WaveController {

    private final WaveManageService waveManageService;

    @Operation(summary = "分页查询波次列表")
    @GetMapping
    public Result<Result.PageData<WaveVo>> page(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String status) {
        IPage<WaveVo> page = waveManageService.pageWaves(pageNo, pageSize, keyword, warehouseId, status);
        return Result.okPage(page.getRecords(), page.getTotal());
    }

    @Operation(summary = "查询波次详情与 SKU 拣货汇总")
    @GetMapping("/{id}")
    public Result<WaveDetailVo> detail(@PathVariable String id) {
        return Result.ok(waveManageService.getWaveDetail(id));
    }

    @Operation(summary = "创建波次（合并已分配出库单）")
    @PostMapping
    public Result<WaveDetailVo> create(@RequestBody WaveCreateDto dto) {
        return Result.ok(waveManageService.createWave(dto));
    }

    @Operation(summary = "确认波次拣货（支持短拣差异录入）")
    @PostMapping("/{id}/pick")
    public Result<WaveDetailVo> pick(@PathVariable String id, @RequestBody WavePickDto dto) {
        return Result.ok(waveManageService.pickWave(id, dto));
    }
}
