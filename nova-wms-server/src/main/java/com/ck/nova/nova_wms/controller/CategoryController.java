package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.entity.WmsProductCategories;
import com.ck.nova.nova_wms.service.WmsProductCategoriesService;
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
 * 物资类别管理接口
 */
@Tag(name = "11. 物资类别", description = "物资分类目录维护")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
public class CategoryController {

    private final WmsProductCategoriesService wmsProductCategoriesService;

    @Operation(summary = "分页查询物资类别")
    @GetMapping
    public Result<Result.PageData<WmsProductCategories>> page(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return Result.ok(wmsProductCategoriesService.pageCategories(pageNo, pageSize, keyword, status));
    }

    @Operation(summary = "获取物资类别下拉选项")
    @GetMapping("/options")
    public Result<List<WmsProductCategories>> options(@RequestParam(required = false) String status) {
        return Result.ok(wmsProductCategoriesService.listOptions(status));
    }

    @Operation(summary = "新建物资类别")
    @PostMapping
    public Result<WmsProductCategories> create(@RequestBody WmsProductCategories category) {
        return Result.ok(wmsProductCategoriesService.createCategory(category));
    }

    @Operation(summary = "编辑物资类别")
    @PutMapping("/{id}")
    public Result<WmsProductCategories> update(@PathVariable String id, @RequestBody WmsProductCategories category) {
        return Result.ok(wmsProductCategoriesService.updateCategory(id, category));
    }

    @Operation(summary = "删除物资类别")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        wmsProductCategoriesService.deleteCategory(id);
        return Result.ok();
    }
}
