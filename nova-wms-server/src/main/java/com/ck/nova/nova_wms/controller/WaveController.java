package com.ck.nova.nova_wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.dto.WaveCreateDto;
import com.ck.nova.nova_wms.dto.WavePickDto;
import com.ck.nova.nova_wms.service.WaveManageService;
import com.ck.nova.nova_wms.vo.WaveDetailVo;
import com.ck.nova.nova_wms.vo.WaveVo;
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
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/waves")
public class WaveController {

    private final WaveManageService waveManageService;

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

    @GetMapping("/{id}")
    public Result<WaveDetailVo> detail(@PathVariable String id) {
        return Result.ok(waveManageService.getWaveDetail(id));
    }

    @PostMapping
    public Result<WaveDetailVo> create(@RequestBody WaveCreateDto dto) {
        return Result.ok(waveManageService.createWave(dto));
    }

    @PostMapping("/{id}/pick")
    public Result<WaveDetailVo> pick(@PathVariable String id, @RequestBody WavePickDto dto) {
        return Result.ok(waveManageService.pickWave(id, dto));
    }
}
