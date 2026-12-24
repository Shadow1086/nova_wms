package com.ck.nova.nova_wms.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.entity.WmsProductCategories;

import java.util.List;

/**
 * 物资类别 Service
 */
public interface WmsProductCategoriesService extends IService<WmsProductCategories> {

    Result.PageData<WmsProductCategories> pageCategories(int pageNo, int pageSize, String keyword, String status);

    List<WmsProductCategories> listOptions(String status);

    WmsProductCategories createCategory(WmsProductCategories category);

    WmsProductCategories updateCategory(String id, WmsProductCategories category);

    void deleteCategory(String id);
}
