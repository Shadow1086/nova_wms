package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.entity.WmsProducts;
import com.ck.nova.nova_wms.service.WmsProductsService;
import com.ck.nova.nova_wms.vo.ProductVo;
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
 * 物资信息管理接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {

    private final WmsProductsService wmsProductsService;

    @GetMapping
    public Result<Result.PageData<ProductVo>> page(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String ownerId,
            @RequestParam(required = false) String status) {
        return Result.ok(wmsProductsService.pageProducts(pageNo, pageSize, keyword, categoryId, ownerId, status));
    }

    @GetMapping("/options")
    public Result<List<ProductVo>> options(
            @RequestParam(required = false) String ownerId,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String keyword) {
        return Result.ok(wmsProductsService.listOptions(ownerId, categoryId, keyword));
    }

    @PostMapping
    public Result<ProductVo> create(@RequestBody WmsProducts product) {
        return Result.ok(wmsProductsService.createProduct(product));
    }

    @PutMapping("/{id}")
    public Result<ProductVo> update(@PathVariable String id, @RequestBody WmsProducts product) {
        return Result.ok(wmsProductsService.updateProduct(id, product));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        wmsProductsService.deleteProduct(id);
        return Result.ok();
    }
}
