package com.ck.nova.nova_wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ck.nova.nova_wms.entity.WmsShipment;
import com.ck.nova.nova_wms.vo.ShipmentVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 发货包裹主表 Mapper
 */
public interface WmsShipmentMapper extends BaseMapper<WmsShipment> {

    IPage<ShipmentVo> selectShipmentPage(
            Page<ShipmentVo> page,
            @Param("keyword") String keyword,
            @Param("orderId") String orderId,
            @Param("status") String status);

    ShipmentVo selectShipmentVoById(@Param("id") String id);

    WmsShipment selectShipmentByIdForUpdate(@Param("id") String id);

    List<Map<String, Object>> selectShipmentDetailsByShipmentIds(@Param("shipmentIds") List<String> shipmentIds);

    Integer selectShippedQuantityByOrderId(@Param("orderId") String orderId);
}
