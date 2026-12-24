package com.ck.nova.nova_wms.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ck.nova.nova_wms.entity.WmsShipmentDetail;
import com.ck.nova.nova_wms.mapper.WmsShipmentDetailMapper;
import com.ck.nova.nova_wms.service.WmsShipmentDetailService;
import org.springframework.stereotype.Service;

/**
 * 发货包裹商品明细 Service 实现
 */
@Service
public class WmsShipmentDetailServiceImpl extends ServiceImpl<WmsShipmentDetailMapper, WmsShipmentDetail>
        implements WmsShipmentDetailService {
}
