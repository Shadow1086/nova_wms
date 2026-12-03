package com.ck.nova.nova_wms.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.entity.WmsInventory;
import com.ck.nova.nova_wms.vo.InventoryVo;

/**
 * 实时库存 Service
 */
public interface WmsInventoryService extends IService<WmsInventory> {

    Result.PageData<InventoryVo> pageInventory(int pageNo, int pageSize, String warehouseId,
                                               String ownerId, String categoryId, String keyword,
                                               String warningType);
}
