package com.ck.nova.nova_wms.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ck.nova.nova_wms.entity.WmsOutOrders;
import com.ck.nova.nova_wms.service.WmsOutOrdersService;
import com.ck.nova.nova_wms.mapper.WmsOutOrdersMapper;
import org.springframework.stereotype.Service;

/**
* @author liang-ht
* @description 针对表【wms_out_orders(出库单主表)】的数据库操作Service实现
* @createDate 2026-11-27 20:28:35
*/
@Service
public class WmsOutOrdersServiceImpl extends ServiceImpl<WmsOutOrdersMapper, WmsOutOrders>
    implements WmsOutOrdersService{

}




