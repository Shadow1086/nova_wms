package com.ck.nova.nova_wms.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ck.nova.nova_wms.entity.WmsInventory;
import com.ck.nova.nova_wms.service.WmsInventoryService;
import com.ck.nova.nova_wms.mapper.WmsInventoryMapper;
import org.springframework.stereotype.Service;

/**
* @author liang-ht
* @description 针对表【wms_inventory(库存表)】的数据库操作Service实现
* @createDate 2026-11-27 20:28:35
*/
@Service
public class WmsInventoryServiceImpl extends ServiceImpl<WmsInventoryMapper, WmsInventory>
    implements WmsInventoryService{

}




