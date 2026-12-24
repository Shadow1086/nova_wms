package com.ck.nova.nova_wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ck.nova.nova_wms.entity.WmsStockInOrders;
import com.ck.nova.nova_wms.vo.InboundOrderItemVo;
import com.ck.nova.nova_wms.vo.InboundOrderVo;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 入库单主表 Mapper，对应表 wms_stock_in_orders
 */
public interface WmsStockInOrdersMapper extends BaseMapper<WmsStockInOrders> {

    IPage<InboundOrderVo> selectInboundOrderPage(
            Page<InboundOrderVo> page,
            @Param("keyword") String keyword,
            @Param("warehouseId") String warehouseId,
            @Param("ownerId") String ownerId,
            @Param("categoryId") String categoryId,
            @Param("productName") String productName,
            @Param("status") String status,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    InboundOrderVo selectInboundOrderById(@Param("id") String id);

    List<InboundOrderItemVo> selectInboundOrderItems(@Param("orderId") String orderId);
}
