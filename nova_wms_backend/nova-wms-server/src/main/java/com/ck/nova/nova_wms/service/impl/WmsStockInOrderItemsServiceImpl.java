package com.ck.nova.nova_wms.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ck.nova.nova_wms.entity.WmsStockInOrderItems;
import com.ck.nova.nova_wms.mapper.WmsStockInOrderItemsMapper;
import com.ck.nova.nova_wms.service.WmsStockInOrderItemsService;
import org.springframework.stereotype.Service;

/**
 * 入库单明细 Service 实现
 */
@Service
public class WmsStockInOrderItemsServiceImpl extends ServiceImpl<WmsStockInOrderItemsMapper, WmsStockInOrderItems>
        implements WmsStockInOrderItemsService {
}
