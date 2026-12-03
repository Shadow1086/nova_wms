package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.entity.WmsProductCategories;
import com.ck.nova.nova_wms.service.WmsProductCategoriesService;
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
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
public class CategoryController {

    private final WmsProductCategoriesService wmsProductCategoriesService;

    @GetMapping
    public Result<Result.PageData<WmsProductCategories>> page(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return Result.ok(wmsProductCategoriesService.pageCategories(pageNo, pageSize, keyword, status));
    }

    @GetMapping("/options")
    public Result<List<WmsProductCategories>> options(@RequestParam(required = false) String status) {
        return Result.ok(wmsProductCategoriesService.listOptions(status));
    }

    @PostMapping
    public Result<WmsProductCategories> create(@RequestBody WmsProductCategories category) {
        return Result.ok(wmsProductCategoriesService.createCategory(category));
    }

    @PutMapping("/{id}")
    public Result<WmsProductCategories> update(@PathVariable String id, @RequestBody WmsProductCategories category) {
        return Result.ok(wmsProductCategoriesService.updateCategory(id, category));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        wmsProductCategoriesService.deleteCategory(id);
        return Result.ok();
    }
}
