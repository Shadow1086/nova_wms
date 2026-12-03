package com.ck.nova.nova_wms.service;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.dto.InboundConfirmDto;
import com.ck.nova.nova_wms.dto.InboundOrderSaveDto;
import com.ck.nova.nova_wms.vo.InboundOrderDetailVo;
import com.ck.nova.nova_wms.vo.InboundOrderVo;

/**
 * 精简入库业务 Service
 */
public interface InboundOrderService {

    Result.PageData<InboundOrderVo> pageOrders(int pageNo, int pageSize, String keyword,
                                               String warehouseId, String ownerId,
                                               String categoryId, String productName,
                                               String status, String startTime, String endTime);

    InboundOrderDetailVo getOrderDetail(String id);

    InboundOrderDetailVo createOrder(InboundOrderSaveDto dto);

    InboundOrderDetailVo updateOrder(String id, InboundOrderSaveDto dto);

    void deleteOrder(String id);

    InboundOrderDetailVo confirmOrder(String id, InboundConfirmDto dto);
}
