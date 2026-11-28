package com.ck.nova.nova_wms.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ck.nova.nova_wms.entity.WmsOutOrdersItems;
import com.ck.nova.nova_wms.service.WmsOutOrdersItemsService;
import com.ck.nova.nova_wms.mapper.WmsOutOrdersItemsMapper;
import org.springframework.stereotype.Service;

/**
* @author liang-ht
* @description 针对表【wms_out_orders_items(出库单明细表)】的数据库操作Service实现
* @createDate 2026-11-27 20:28:35
*/
@Service
public class WmsOutOrdersItemsServiceImpl extends ServiceImpl<WmsOutOrdersItemsMapper, WmsOutOrdersItems>
    implements WmsOutOrdersItemsService{

}




