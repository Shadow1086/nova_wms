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
import com.ck.nova.nova_wms.dto.CargoOwnerFetchDto;
import com.ck.nova.nova_wms.entity.WmsCargoOwners;
import com.ck.nova.nova_wms.entity.WmsProducts;
import com.ck.nova.nova_wms.mapper.WmsCargoOwnersMapper;
import com.ck.nova.nova_wms.mapper.WmsProductsMapper;
import com.ck.nova.nova_wms.service.WmsCargoOwnersService;
import com.ck.nova.nova_wms.vo.CargoOwnerFetchVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 货主信息 Service 实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class WmsCargoOwnersServiceImpl extends ServiceImpl<WmsCargoOwnersMapper, WmsCargoOwners>
        implements WmsCargoOwnersService {

    private final WmsCargoOwnersMapper wmsCargoOwnersMapper;
    private final WmsProductsMapper wmsProductsMapper;

    @Override
    public Result<Result.PageData<CargoOwnerFetchVo>> fetchCargoOwner(CargoOwnerFetchDto dto) {
        int pageNo = dto != null ? dto.resolvedPageNo() : 1;
        int pageSize = dto != null ? dto.resolvedPageSize() : 10;
        IPage<WmsCargoOwners> queryPage = new Page<>(pageNo, pageSize);

        LambdaQueryWrapper<WmsCargoOwners> wrapper = new LambdaQueryWrapper<>();
        if (dto != null) {
            if (StrUtil.isNotBlank(dto.ownerName())) {
                wrapper.like(WmsCargoOwners::getOwnerName, dto.ownerName().trim());
            }
            if (StrUtil.isNotBlank(dto.keyword())) {
                String kw = dto.keyword().trim();
                wrapper.and(w -> w.like(WmsCargoOwners::getOwnerCode, kw)
                        .or()
                        .like(WmsCargoOwners::getOwnerName, kw)
                        .or()
                        .like(WmsCargoOwners::getContactPerson, kw));
            }
            if (StrUtil.isNotBlank(dto.status())) {
                wrapper.eq(WmsCargoOwners::getStatus, dto.status().trim());
            }
            if (StrUtil.isNotBlank(dto.sysOrgCode())) {
                wrapper.eq(WmsCargoOwners::getSysOrgCode, dto.sysOrgCode().trim());
            }
        }
        wrapper.orderByDesc(WmsCargoOwners::getCreateTime);

        IPage<WmsCargoOwners> resultPage = this.wmsCargoOwnersMapper.selectPage(queryPage, wrapper);
        return Result.okPage(this.toCargoOwnerVo(resultPage.getRecords()), resultPage.getTotal());
    }

    @Override
    public List<CargoOwnerFetchVo> listOptions(String status) {
        LambdaQueryWrapper<WmsCargoOwners> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(WmsCargoOwners::getStatus, status.trim());
        }
        wrapper.orderByAsc(WmsCargoOwners::getOwnerCode);
        return toCargoOwnerVo(this.list(wrapper));
    }

    @Override
    public WmsCargoOwners createCargoOwner(WmsCargoOwners owner) {
        if (owner == null || StrUtil.isBlank(owner.getOwnerCode()) || StrUtil.isBlank(owner.getOwnerName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "货主编码和货主名称不能为空");
        }
        String code = owner.getOwnerCode().trim();
        long dupCount = this.count(new LambdaQueryWrapper<WmsCargoOwners>()
                .eq(WmsCargoOwners::getOwnerCode, code));
        if (dupCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "货主编码已存在: " + code);
        }
        owner.setId(null);
        owner.setOwnerCode(code);
        owner.setOwnerName(owner.getOwnerName().trim());
        if (StrUtil.isBlank(owner.getStatus())) {
            owner.setStatus("ACTIVE");
        }
        if (owner.getTenantId() == null) {
            owner.setTenantId(0);
        }
        owner.setCreateBy(AuthContext.getUsernameOrDefault());
        owner.setCreateTime(LocalDateTime.now());
        this.save(owner);
        return owner;
    }

    @Override
    public WmsCargoOwners updateCargoOwner(String id, WmsCargoOwners owner) {
        WmsCargoOwners existing = this.getById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "货主不存在");
        }
        if (owner == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "更新参数不能为空");
        }
        if (StrUtil.isNotBlank(owner.getOwnerCode())) {
            String newCode = owner.getOwnerCode().trim();
            long dupCount = this.count(new LambdaQueryWrapper<WmsCargoOwners>()
                    .eq(WmsCargoOwners::getOwnerCode, newCode)
                    .ne(WmsCargoOwners::getId, id));
            if (dupCount > 0) {
                throw new BusinessException(ResultCode.CONFLICT, "货主编码已存在: " + newCode);
            }
            existing.setOwnerCode(newCode);
        }
        if (StrUtil.isNotBlank(owner.getOwnerName())) {
            existing.setOwnerName(owner.getOwnerName().trim());
        }
        if (owner.getContactPerson() != null) {
            existing.setContactPerson(StrUtil.trimToNull(owner.getContactPerson()));
        }
        if (owner.getContactPhone() != null) {
            existing.setContactPhone(StrUtil.trimToNull(owner.getContactPhone()));
        }
        if (owner.getPhone() != null) {
            existing.setPhone(StrUtil.trimToNull(owner.getPhone()));
        }
        if (owner.getEmail() != null) {
            existing.setEmail(StrUtil.trimToNull(owner.getEmail()));
        }
        if (owner.getAddress() != null) {
            existing.setAddress(StrUtil.trimToNull(owner.getAddress()));
        }
        if (owner.getCity() != null) {
            existing.setCity(StrUtil.trimToNull(owner.getCity()));
        }
        if (owner.getCountry() != null) {
            existing.setCountry(StrUtil.trimToNull(owner.getCountry()));
        }
        if (owner.getLegalPerson() != null) {
            existing.setLegalPerson(StrUtil.trimToNull(owner.getLegalPerson()));
        }
        if (owner.getLicenseValidDate() != null) {
            existing.setLicenseValidDate(owner.getLicenseValidDate());
        }
        if (owner.getRemarks() != null) {
            existing.setRemarks(StrUtil.trimToNull(owner.getRemarks()));
        }
        if (StrUtil.isNotBlank(owner.getStatus())) {
            existing.setStatus(owner.getStatus().trim());
        }
        existing.setUpdateBy(AuthContext.getUsernameOrDefault());
        existing.setUpdateTime(LocalDateTime.now());
        this.updateById(existing);
        return existing;
    }

    @Override
    public void deleteCargoOwner(String id) {
        WmsCargoOwners existing = this.getById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "货主不存在");
        }
        Long productCount = wmsProductsMapper.selectCount(new LambdaQueryWrapper<WmsProducts>()
                .eq(WmsProducts::getOwnerId, id));
        if (productCount != null && productCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "该货主下存在物资信息，无法删除");
        }
        this.removeById(id);
    }

    private List<CargoOwnerFetchVo> toCargoOwnerVo(List<WmsCargoOwners> list) {
        List<CargoOwnerFetchVo> result = new ArrayList<>();
        if (list == null || list.isEmpty()) {
            return result;
        }
        for (WmsCargoOwners wmsCargoOwner : list) {
            CargoOwnerFetchVo vo = new CargoOwnerFetchVo();
            BeanUtil.copyProperties(wmsCargoOwner, vo);
            result.add(vo);
        }
        return result;
    }
}
