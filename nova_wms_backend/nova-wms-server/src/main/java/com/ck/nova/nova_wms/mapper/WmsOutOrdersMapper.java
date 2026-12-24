package com.ck.nova.nova_wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ck.nova.nova_wms.entity.WmsInventory;
import com.ck.nova.nova_wms.entity.WmsOutOrders;
import com.ck.nova.nova_wms.vo.OutboundOrderDetailVo;
import com.ck.nova.nova_wms.vo.OutboundOrderVo;
import com.ck.nova.nova_wms.vo.OutboundStatsVo;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 出库单主表 Mapper，包含出库查询、FEFO 行锁分配与出库多维统计 SQL
 */
public interface WmsOutOrdersMapper extends BaseMapper<WmsOutOrders> {

    IPage<OutboundOrderVo> selectOutboundOrderPage(
            Page<OutboundOrderVo> page,
            @Param("keyword") String keyword,
            @Param("warehouseId") String warehouseId,
            @Param("ownerId") String ownerId,
            @Param("categoryId") String categoryId,
            @Param("productName") String productName,
            @Param("status") String status,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    OutboundOrderVo selectOutboundOrderHeaderById(@Param("id") String id);

    List<OutboundOrderDetailVo.OrderItemVo> selectOrderItemsByOrderId(@Param("orderId") String orderId);

    List<OutboundOrderDetailVo.AllocationVo> selectAllocationsByOrderId(@Param("orderId") String orderId);

    Integer selectEligibleAvailableQuantity(
            @Param("warehouseId") String warehouseId,
            @Param("ownerId") String ownerId,
            @Param("skuId") String skuId,
            @Param("today") LocalDate today);

    List<WmsInventory> selectEligibleInventoryForUpdate(
            @Param("warehouseId") String warehouseId,
            @Param("ownerId") String ownerId,
            @Param("skuId") String skuId,
            @Param("today") LocalDate today);

    int allocateInventoryAtomic(
            @Param("id") String id,
            @Param("qty") int qty,
            @Param("operator") String operator,
            @Param("now") LocalDateTime now);

    int releaseInventoryAtomic(
            @Param("id") String id,
            @Param("qty") int qty,
            @Param("operator") String operator,
            @Param("now") LocalDateTime now);

    WmsInventory selectInventoryByIdForUpdate(@Param("id") String id);

    int deductInventoryForHandover(
            @Param("id") String id,
            @Param("qty") int qty,
            @Param("operator") String operator,
            @Param("now") LocalDateTime now);

    List<OutboundStatsVo.StatsRowVo> selectOutboundStatsRows(
            @Param("dimension") String dimension,
            @Param("warehouseId") String warehouseId,
            @Param("ownerId") String ownerId,
            @Param("categoryId") String categoryId,
            @Param("productName") String productName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    OutboundStatsVo selectOutboundStatsSummary(
            @Param("warehouseId") String warehouseId,
            @Param("ownerId") String ownerId,
            @Param("categoryId") String categoryId,
            @Param("productName") String productName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    List<OutboundStatsVo.StatsRowVo> callOutboundSummaryProcedure(
            @Param("dimension") String dimension,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
