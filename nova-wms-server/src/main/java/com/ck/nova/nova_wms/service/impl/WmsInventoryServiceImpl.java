package com.ck.nova.nova_wms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.entity.WmsInventory;
import com.ck.nova.nova_wms.mapper.WmsInventoryMapper;
import com.ck.nova.nova_wms.service.WmsInventoryService;
import com.ck.nova.nova_wms.vo.InventoryVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * 实时库存 Service 实现
 */
@Service
@RequiredArgsConstructor
public class WmsInventoryServiceImpl extends ServiceImpl<WmsInventoryMapper, WmsInventory>
        implements WmsInventoryService {

    /** 低库存预警阈值（可用数量 <= 20 触发预警） */
    private static final int LOW_STOCK_THRESHOLD = 20;

    /** 临期预警天数（30 天内到期触发临期预警） */
    private static final int EXPIRING_DAYS = 30;

    private final WmsInventoryMapper wmsInventoryMapper;

    @Override
    public Result.PageData<InventoryVo> pageInventory(int pageNo, int pageSize, String warehouseId,
                                                      String ownerId, String categoryId, String keyword,
                                                      String warningType) {
        LocalDate today = LocalDate.now();
        LocalDate expiringDeadline = today.plusDays(EXPIRING_DAYS);
        String normalizedWarning = StrUtil.isNotBlank(warningType) ? warningType.trim().toUpperCase() : null;

        IPage<InventoryVo> page = wmsInventoryMapper.selectInventoryPage(
                new Page<>(pageNo, pageSize),
                StrUtil.trimToNull(warehouseId),
                StrUtil.trimToNull(ownerId),
                StrUtil.trimToNull(categoryId),
                StrUtil.trimToNull(keyword),
                normalizedWarning,
                today,
                expiringDeadline,
                LOW_STOCK_THRESHOLD
        );
        return Result.okPage(page.getRecords(), page.getTotal()).getData();
    }
}
