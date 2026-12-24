package com.ck.nova.nova_wms.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.entity.WmsWarehouses;

import java.util.List;

/**
 * 仓库信息 Service
 */
public interface WmsWarehousesService extends IService<WmsWarehouses> {

    Result.PageData<WmsWarehouses> pageWarehouses(int pageNo, int pageSize, String keyword, String status);

    List<WmsWarehouses> listOptions(String status);

    WmsWarehouses createWarehouse(WmsWarehouses warehouse);

    WmsWarehouses updateWarehouse(String id, WmsWarehouses warehouse);

    void deleteWarehouse(String id);
}
