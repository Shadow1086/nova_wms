package com.ck.nova.nova_wms.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ck.nova.nova_wms.entity.WmsProducts;
import com.ck.nova.nova_wms.service.WmsProductsService;
import com.ck.nova.nova_wms.mapper.WmsProductsMapper;
import org.springframework.stereotype.Service;

/**
* @author liang-ht
* @description 针对表【wms_products】的数据库操作Service实现
* @createDate 2026-11-27 20:28:35
*/
@Service
public class WmsProductsServiceImpl extends ServiceImpl<WmsProductsMapper, WmsProducts>
    implements WmsProductsService{

}




