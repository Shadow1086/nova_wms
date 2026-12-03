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
import com.ck.nova.nova_wms.entity.WmsProductCategories;
import com.ck.nova.nova_wms.entity.WmsProducts;
import com.ck.nova.nova_wms.mapper.WmsProductCategoriesMapper;
import com.ck.nova.nova_wms.mapper.WmsProductsMapper;
import com.ck.nova.nova_wms.service.WmsProductCategoriesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物资类别 Service 实现
 */
@Service
@RequiredArgsConstructor
public class WmsProductCategoriesServiceImpl extends ServiceImpl<WmsProductCategoriesMapper, WmsProductCategories>
        implements WmsProductCategoriesService {

    private final WmsProductsMapper wmsProductsMapper;

    @Override
    public Result.PageData<WmsProductCategories> pageCategories(int pageNo, int pageSize, String keyword, String status) {
        LambdaQueryWrapper<WmsProductCategories> wrapper = new LambdaQueryWrapper<>();
        // 过滤虚拟根节点（id = '0'）以免干扰常规管理列表
        wrapper.ne(WmsProductCategories::getId, "0");
        if (StrUtil.isNotBlank(keyword)) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(WmsProductCategories::getCategoryCode, kw)
                    .or()
                    .like(WmsProductCategories::getCategoryName, kw));
        }
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(WmsProductCategories::getStatus, status.trim());
        }
        wrapper.orderByAsc(WmsProductCategories::getCategoryCode);
        IPage<WmsProductCategories> page = this.page(new Page<>(pageNo, pageSize), wrapper);
        return Result.okPage(page.getRecords(), page.getTotal()).getData();
    }

    @Override
    public List<WmsProductCategories> listOptions(String status) {
        LambdaQueryWrapper<WmsProductCategories> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(WmsProductCategories::getId, "0");
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(WmsProductCategories::getStatus, status.trim());
        }
        wrapper.orderByAsc(WmsProductCategories::getCategoryCode);
        return this.list(wrapper);
    }

    @Override
    public WmsProductCategories createCategory(WmsProductCategories category) {
        if (category == null || StrUtil.isBlank(category.getCategoryName())
                || StrUtil.isBlank(category.getCategoryCode())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "类别名称和类别编码不能为空");
        }
        String code = category.getCategoryCode().trim();
        long dupCount = this.count(new LambdaQueryWrapper<WmsProductCategories>()
                .eq(WmsProductCategories::getCategoryCode, code));
        if (dupCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "类别编码已存在: " + code);
        }
        category.setId(null);
        category.setCategoryCode(code);
        category.setCategoryName(category.getCategoryName().trim());
        if (StrUtil.isBlank(category.getParentId())) {
            category.setParentId("0");
        }
        if (StrUtil.isBlank(category.getStatus())) {
            category.setStatus("1");
        }
        if (StrUtil.isBlank(category.getHasChild())) {
            category.setHasChild("0");
        }
        if (category.getTenantId() == null) {
            category.setTenantId(0);
        }
        category.setCreateBy(AuthContext.getUsernameOrDefault());
        category.setCreateTime(LocalDateTime.now());
        this.save(category);
        return category;
    }

    @Override
    public WmsProductCategories updateCategory(String id, WmsProductCategories category) {
        WmsProductCategories existing = this.getById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "物资类别不存在");
        }
        if (category == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "更新参数不能为空");
        }
        if (StrUtil.isNotBlank(category.getCategoryCode())) {
            String newCode = category.getCategoryCode().trim();
            long dupCount = this.count(new LambdaQueryWrapper<WmsProductCategories>()
                    .eq(WmsProductCategories::getCategoryCode, newCode)
                    .ne(WmsProductCategories::getId, id));
            if (dupCount > 0) {
                throw new BusinessException(ResultCode.CONFLICT, "类别编码已存在: " + newCode);
            }
            existing.setCategoryCode(newCode);
        }
        if (StrUtil.isNotBlank(category.getCategoryName())) {
            existing.setCategoryName(category.getCategoryName().trim());
        }
        if (StrUtil.isNotBlank(category.getParentId())) {
            if (id.equals(category.getParentId().trim())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "父类别不能设置为自身");
            }
            existing.setParentId(category.getParentId().trim());
        }
        if (StrUtil.isNotBlank(category.getStatus())) {
            existing.setStatus(category.getStatus().trim());
        }
        existing.setUpdateBy(AuthContext.getUsernameOrDefault());
        existing.setUpdateTime(LocalDateTime.now());
        this.updateById(existing);
        return existing;
    }

    @Override
    public void deleteCategory(String id) {
        WmsProductCategories existing = this.getById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "物资类别不存在");
        }
        // 若存在子分类，禁止删除
        long childCount = this.count(new LambdaQueryWrapper<WmsProductCategories>()
                .eq(WmsProductCategories::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "该类别下存在子类别，无法删除");
        }
        // 若存在关联物资，禁止删除
        Long productCount = wmsProductsMapper.selectCount(new LambdaQueryWrapper<WmsProducts>()
                .eq(WmsProducts::getCategoryId, id));
        if (productCount != null && productCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "该类别已被物资引用，无法删除");
        }
        this.removeById(id);
    }
}
