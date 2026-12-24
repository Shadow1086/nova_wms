package com.ck.nova.nova_wms.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ck.it.constant.ResultCode;
import com.ck.it.exception.BusinessException;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.config.AuthContext;
import com.ck.nova.nova_wms.entity.WmsCargoOwners;
import com.ck.nova.nova_wms.entity.WmsInventory;
import com.ck.nova.nova_wms.entity.WmsProductCategories;
import com.ck.nova.nova_wms.entity.WmsProducts;
import com.ck.nova.nova_wms.mapper.WmsCargoOwnersMapper;
import com.ck.nova.nova_wms.mapper.WmsInventoryMapper;
import com.ck.nova.nova_wms.mapper.WmsProductCategoriesMapper;
import com.ck.nova.nova_wms.mapper.WmsProductsMapper;
import com.ck.nova.nova_wms.service.WmsProductsService;
import com.ck.nova.nova_wms.vo.ProductVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 物资信息 Service 实现
 */
@Service
@RequiredArgsConstructor
public class WmsProductsServiceImpl extends ServiceImpl<WmsProductsMapper, WmsProducts>
        implements WmsProductsService {

    private final WmsProductCategoriesMapper wmsProductCategoriesMapper;
    private final WmsCargoOwnersMapper wmsCargoOwnersMapper;
    private final WmsInventoryMapper wmsInventoryMapper;

    @Override
    public Result.PageData<ProductVo> pageProducts(int pageNo, int pageSize, String keyword,
                                                   String categoryId, String ownerId, String status) {
        LambdaQueryWrapper<WmsProducts> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(WmsProducts::getProductName, kw)
                    .or()
                    .like(WmsProducts::getProductCode, kw)
                    .or()
                    .like(WmsProducts::getProductBarcode, kw));
        }
        if (StrUtil.isNotBlank(categoryId)) {
            wrapper.eq(WmsProducts::getCategoryId, categoryId.trim());
        }
        if (StrUtil.isNotBlank(ownerId)) {
            wrapper.eq(WmsProducts::getOwnerId, ownerId.trim());
        }
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(WmsProducts::getStatus, status.trim());
        }
        wrapper.orderByDesc(WmsProducts::getCreateTime);
        IPage<WmsProducts> page = this.page(new Page<>(pageNo, pageSize), wrapper);
        return Result.okPage(enrichProductVos(page.getRecords()), page.getTotal()).getData();
    }

    @Override
    public List<ProductVo> listOptions(String ownerId, String categoryId, String keyword) {
        LambdaQueryWrapper<WmsProducts> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(ownerId)) {
            wrapper.eq(WmsProducts::getOwnerId, ownerId.trim());
        }
        if (StrUtil.isNotBlank(categoryId)) {
            wrapper.eq(WmsProducts::getCategoryId, categoryId.trim());
        }
        if (StrUtil.isNotBlank(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(WmsProducts::getProductName, kw)
                    .or()
                    .like(WmsProducts::getProductCode, kw));
        }
        wrapper.orderByAsc(WmsProducts::getProductCode);
        return enrichProductVos(this.list(wrapper));
    }

    @Override
    public ProductVo createProduct(WmsProducts product) {
        if (product == null || StrUtil.isBlank(product.getProductName())
                || StrUtil.isBlank(product.getOwnerId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "物资名称和货主不能为空");
        }
        validatePrice(product.getUnitPrice());
        validateUniqueConstraints(null, product.getOwnerId().trim(), product.getProductCode(), product.getProductBarcode());

        product.setId(null);
        product.setProductName(product.getProductName().trim());
        product.setOwnerId(product.getOwnerId().trim());
        if (StrUtil.isNotBlank(product.getProductCode())) {
            product.setProductCode(product.getProductCode().trim());
        }
        if (StrUtil.isNotBlank(product.getProductBarcode())) {
            product.setProductBarcode(product.getProductBarcode().trim());
        }
        if (product.getUnitPrice() == null) {
            product.setUnitPrice(BigDecimal.ZERO);
        }
        if (StrUtil.isBlank(product.getStatus())) {
            product.setStatus("ACTIVE");
        }
        if (product.getTenantId() == null) {
            product.setTenantId(0);
        }
        product.setCreateBy(AuthContext.getUsernameOrDefault());
        product.setCreateTime(LocalDateTime.now());
        this.save(product);
        return enrichProductVos(List.of(product)).get(0);
    }

    @Override
    public ProductVo updateProduct(String id, WmsProducts product) {
        WmsProducts existing = this.getById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "物资不存在");
        }
        if (product == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "更新参数不能为空");
        }
        validatePrice(product.getUnitPrice());

        String targetOwnerId = StrUtil.isNotBlank(product.getOwnerId())
                ? product.getOwnerId().trim() : existing.getOwnerId();
        String targetCode = product.getProductCode() != null
                ? StrUtil.trimToNull(product.getProductCode()) : existing.getProductCode();
        String targetBarcode = product.getProductBarcode() != null
                ? StrUtil.trimToNull(product.getProductBarcode()) : existing.getProductBarcode();
        validateUniqueConstraints(id, targetOwnerId, targetCode, targetBarcode);

        if (StrUtil.isNotBlank(product.getProductName())) {
            existing.setProductName(product.getProductName().trim());
        }
        existing.setOwnerId(targetOwnerId);
        existing.setProductCode(targetCode);
        existing.setProductBarcode(targetBarcode);
        if (product.getCategoryId() != null) {
            existing.setCategoryId(StrUtil.trimToNull(product.getCategoryId()));
        }
        if (product.getUnit() != null) {
            existing.setUnit(StrUtil.trimToNull(product.getUnit()));
        }
        if (product.getUnitPrice() != null) {
            existing.setUnitPrice(product.getUnitPrice());
        }
        if (product.getProductSpec() != null) {
            existing.setProductSpec(StrUtil.trimToNull(product.getProductSpec()));
        }
        if (product.getProductBrand() != null) {
            existing.setProductBrand(StrUtil.trimToNull(product.getProductBrand()));
        }
        if (product.getPackagingSpec() != null) {
            existing.setPackagingSpec(StrUtil.trimToNull(product.getPackagingSpec()));
        }
        if (product.getShelfLife() != null) {
            existing.setShelfLife(product.getShelfLife());
        }
        if (product.getMaintenanceCycle() != null) {
            existing.setMaintenanceCycle(product.getMaintenanceCycle());
        }
        if (product.getIsExpiryControlled() != null) {
            existing.setIsExpiryControlled(product.getIsExpiryControlled());
        }
        if (product.getWidth() != null) {
            existing.setWidth(product.getWidth());
        }
        if (product.getLength() != null) {
            existing.setLength(product.getLength());
        }
        if (product.getHeight() != null) {
            existing.setHeight(product.getHeight());
        }
        if (product.getVolume() != null) {
            existing.setVolume(product.getVolume());
        }
        if (product.getGrossWeight() != null) {
            existing.setGrossWeight(product.getGrossWeight());
        }
        if (product.getNetWeight() != null) {
            existing.setNetWeight(product.getNetWeight());
        }
        if (StrUtil.isNotBlank(product.getStatus())) {
            existing.setStatus(product.getStatus().trim());
        }
        existing.setUpdateBy(AuthContext.getUsernameOrDefault());
        existing.setUpdateTime(LocalDateTime.now());
        this.updateById(existing);
        return enrichProductVos(List.of(existing)).get(0);
    }

    @Override
    public void deleteProduct(String id) {
        WmsProducts existing = this.getById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "物资不存在");
        }
        Long stockCount = wmsInventoryMapper.selectCount(new LambdaQueryWrapper<WmsInventory>()
                .eq(WmsInventory::getProductId, id)
                .gt(WmsInventory::getStockQuantity, 0));
        if (stockCount != null && stockCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "该物资仍有在库库存，无法删除");
        }
        this.removeById(id);
    }

    private void validatePrice(BigDecimal unitPrice) {
        if (unitPrice != null && unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "参考单价不能为负数");
        }
    }

    private void validateUniqueConstraints(String excludeId, String ownerId, String productCode, String productBarcode) {
        if (StrUtil.isNotBlank(ownerId) && StrUtil.isNotBlank(productCode)) {
            LambdaQueryWrapper<WmsProducts> codeWrapper = new LambdaQueryWrapper<WmsProducts>()
                    .eq(WmsProducts::getOwnerId, ownerId)
                    .eq(WmsProducts::getProductCode, productCode.trim());
            if (excludeId != null) {
                codeWrapper.ne(WmsProducts::getId, excludeId);
            }
            if (this.count(codeWrapper) > 0) {
                throw new BusinessException(ResultCode.CONFLICT, "同一货主下物资编码已存在: " + productCode);
            }
        }
        if (StrUtil.isNotBlank(productBarcode)) {
            LambdaQueryWrapper<WmsProducts> barcodeWrapper = new LambdaQueryWrapper<WmsProducts>()
                    .eq(WmsProducts::getProductBarcode, productBarcode.trim());
            if (excludeId != null) {
                barcodeWrapper.ne(WmsProducts::getId, excludeId);
            }
            if (this.count(barcodeWrapper) > 0) {
                throw new BusinessException(ResultCode.CONFLICT, "物资条码已存在: " + productBarcode);
            }
        }
    }

    private List<ProductVo> enrichProductVos(List<WmsProducts> products) {
        if (products == null || products.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> categoryIds = products.stream()
                .map(WmsProducts::getCategoryId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        Set<String> ownerIds = products.stream()
                .map(WmsProducts::getOwnerId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());

        Map<String, String> categoryMap = new HashMap<>();
        if (!categoryIds.isEmpty()) {
            wmsProductCategoriesMapper.selectBatchIds(categoryIds)
                    .forEach(c -> categoryMap.put(c.getId(), c.getCategoryName()));
        }
        Map<String, String> ownerMap = new HashMap<>();
        if (!ownerIds.isEmpty()) {
            wmsCargoOwnersMapper.selectBatchIds(ownerIds)
                    .forEach(o -> ownerMap.put(o.getId(), o.getOwnerName()));
        }

        return products.stream()
                .filter(Objects::nonNull)
                .map(p -> {
                    ProductVo vo = new ProductVo();
                    BeanUtil.copyProperties(p, vo);
                    vo.setCategoryName(categoryMap.getOrDefault(p.getCategoryId(), ""));
                    vo.setOwnerName(ownerMap.getOrDefault(p.getOwnerId(), ""));
                    return vo;
                })
                .toList();
    }
}
