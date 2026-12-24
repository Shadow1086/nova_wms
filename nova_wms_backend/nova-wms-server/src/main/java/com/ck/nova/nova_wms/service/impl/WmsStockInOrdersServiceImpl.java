package com.ck.nova.nova_wms.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ck.nova.nova_wms.entity.WmsStockInOrders;
import com.ck.nova.nova_wms.mapper.WmsStockInOrdersMapper;
import com.ck.nova.nova_wms.service.WmsStockInOrdersService;
import org.springframework.stereotype.Service;

/**
 * 入库单主表 Service 实现
 */
@Service
public class WmsStockInOrdersServiceImpl extends ServiceImpl<WmsStockInOrdersMapper, WmsStockInOrders>
        implements WmsStockInOrdersService {
}
