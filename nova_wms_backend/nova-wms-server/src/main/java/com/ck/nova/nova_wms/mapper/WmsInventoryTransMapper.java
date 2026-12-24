package com.ck.nova.nova_wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ck.nova.nova_wms.entity.WmsInventoryTrans;
import com.ck.nova.nova_wms.vo.InventoryTransVo;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * 库存流水 Mapper，对应表 wms_inventory_trans
 */
public interface WmsInventoryTransMapper extends BaseMapper<WmsInventoryTrans> {

    IPage<InventoryTransVo> selectTransPage(
            Page<InventoryTransVo> page,
            @Param("referenceNumber") String referenceNumber,
            @Param("productId") String productId,
            @Param("keyword") String keyword,
            @Param("transactionType") String transactionType,
            @Param("batchNumber") String batchNumber,
            @Param("locationCode") String locationCode,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
