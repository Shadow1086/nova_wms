package com.ck.nova.nova_wms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ck.it.constant.ResultCode;
import com.ck.it.exception.BusinessException;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.config.AuthContext;
import com.ck.nova.nova_wms.entity.WmsInventory;
import com.ck.nova.nova_wms.entity.WmsWarehouses;
import com.ck.nova.nova_wms.mapper.WmsInventoryMapper;
import com.ck.nova.nova_wms.mapper.WmsWarehousesMapper;
import com.ck.nova.nova_wms.service.WmsWarehousesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 仓库信息 Service 实现
 */
@Service
@RequiredArgsConstructor
public class WmsWarehousesServiceImpl extends ServiceImpl<WmsWarehousesMapper, WmsWarehouses>
        implements WmsWarehousesService {

    private final WmsInventoryMapper wmsInventoryMapper;

    @Override
    public Result.PageData<WmsWarehouses> pageWarehouses(int pageNo, int pageSize, String keyword, String status) {
        LambdaQueryWrapper<WmsWarehouses> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(WmsWarehouses::getWarehouseCode, kw)
                    .or()
                    .like(WmsWarehouses::getWarehouseName, kw));
        }
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(WmsWarehouses::getStatus, status.trim());
        }
        wrapper.orderByDesc(WmsWarehouses::getCreateTime);
        IPage<WmsWarehouses> page = this.page(new Page<>(pageNo, pageSize), wrapper);
        return Result.okPage(page.getRecords(), page.getTotal()).getData();
    }

    @Override
    public List<WmsWarehouses> listOptions(String status) {
        LambdaQueryWrapper<WmsWarehouses> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(WmsWarehouses::getStatus, status.trim());
        }
        wrapper.orderByAsc(WmsWarehouses::getWarehouseCode);
        return this.list(wrapper);
    }

    @Override
    public WmsWarehouses createWarehouse(WmsWarehouses warehouse) {
        if (warehouse == null || StrUtil.isBlank(warehouse.getWarehouseCode())
                || StrUtil.isBlank(warehouse.getWarehouseName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "仓库代码和仓库名称不能为空");
        }
        String code = warehouse.getWarehouseCode().trim();
        long dupCount = this.count(new LambdaQueryWrapper<WmsWarehouses>()
                .eq(WmsWarehouses::getWarehouseCode, code));
        if (dupCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "仓库代码已存在: " + code);
        }
        warehouse.setId(null);
        warehouse.setWarehouseCode(code);
        warehouse.setWarehouseName(warehouse.getWarehouseName().trim());
        if (StrUtil.isBlank(warehouse.getWarehouseAttr())) {
            warehouse.setWarehouseAttr("FINISHED_GOODS");
        }
        if (StrUtil.isBlank(warehouse.getStatus())) {
            warehouse.setStatus("ACTIVE");
        }
        warehouse.setCreateBy(AuthContext.getUsernameOrDefault());
        warehouse.setCreateTime(LocalDateTime.now());
        if (warehouse.getTenantId() == null) {
            warehouse.setTenantId(0);
        }
        this.save(warehouse);
        return warehouse;
    }

    @Override
    public WmsWarehouses updateWarehouse(String id, WmsWarehouses warehouse) {
        WmsWarehouses existing = this.getById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "仓库不存在");
        }
        if (warehouse == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "更新参数不能为空");
        }
        if (StrUtil.isNotBlank(warehouse.getWarehouseCode())) {
            String newCode = warehouse.getWarehouseCode().trim();
            long dupCount = this.count(new LambdaQueryWrapper<WmsWarehouses>()
                    .eq(WmsWarehouses::getWarehouseCode, newCode)
                    .ne(WmsWarehouses::getId, id));
            if (dupCount > 0) {
                throw new BusinessException(ResultCode.CONFLICT, "仓库代码已存在: " + newCode);
            }
            existing.setWarehouseCode(newCode);
        }
        if (StrUtil.isNotBlank(warehouse.getWarehouseName())) {
            existing.setWarehouseName(warehouse.getWarehouseName().trim());
        }
        if (StrUtil.isNotBlank(warehouse.getWarehouseAttr())) {
            existing.setWarehouseAttr(warehouse.getWarehouseAttr().trim());
        }
        if (StrUtil.isNotBlank(warehouse.getStatus())) {
            existing.setStatus(warehouse.getStatus().trim());
        }
        existing.setUpdateBy(AuthContext.getUsernameOrDefault());
        existing.setUpdateTime(LocalDateTime.now());
        this.updateById(existing);
        return existing;
    }

    @Override
    public void deleteWarehouse(String id) {
        WmsWarehouses existing = this.getById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "仓库不存在");
        }
        Long stockCount = wmsInventoryMapper.selectCount(new LambdaQueryWrapper<WmsInventory>()
                .eq(WmsInventory::getWarehouseId, id)
                .gt(WmsInventory::getStockQuantity, 0));
        if (stockCount != null && stockCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "该仓库仍有在库物资，无法删除");
        }
        this.removeById(id);
    }
}
