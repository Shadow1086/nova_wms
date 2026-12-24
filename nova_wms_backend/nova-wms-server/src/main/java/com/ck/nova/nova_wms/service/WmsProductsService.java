package com.ck.nova.nova_wms.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.entity.WmsProducts;
import com.ck.nova.nova_wms.vo.ProductVo;

import java.util.List;

/**
 * 物资信息 Service
 */
public interface WmsProductsService extends IService<WmsProducts> {

    Result.PageData<ProductVo> pageProducts(int pageNo, int pageSize, String keyword,
                                            String categoryId, String ownerId, String status);

    List<ProductVo> listOptions(String ownerId, String categoryId, String keyword);

    ProductVo createProduct(WmsProducts product);

    ProductVo updateProduct(String id, WmsProducts product);

    void deleteProduct(String id);
}
