package com.ck.nova.nova_wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ck.nova.nova_wms.entity.WmsInventory;
import com.ck.nova.nova_wms.vo.InventoryVo;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

/**
 * 实时库存 Mapper，对应表 wms_inventory
 */
public interface WmsInventoryMapper extends BaseMapper<WmsInventory> {

    IPage<InventoryVo> selectInventoryPage(
            Page<InventoryVo> page,
            @Param("warehouseId") String warehouseId,
            @Param("ownerId") String ownerId,
            @Param("categoryId") String categoryId,
            @Param("keyword") String keyword,
            @Param("warningType") String warningType,
            @Param("today") LocalDate today,
            @Param("expiringDeadline") LocalDate expiringDeadline,
            @Param("lowStockThreshold") int lowStockThreshold);
}
