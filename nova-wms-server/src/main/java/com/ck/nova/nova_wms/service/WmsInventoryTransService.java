package com.ck.nova.nova_wms.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.entity.WmsInventoryTrans;
import com.ck.nova.nova_wms.vo.InventoryTransVo;

/**
 * 库存流水 Service
 */
public interface WmsInventoryTransService extends IService<WmsInventoryTrans> {

    Result.PageData<InventoryTransVo> pageTrans(int pageNo, int pageSize, String referenceNumber,
                                                String productId, String keyword, String transactionType,
                                                String batchNumber, String locationCode,
                                                String startTime, String endTime);
}
