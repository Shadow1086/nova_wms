package com.ck.nova.nova_wms.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ck.it.constant.ResultCode;
import com.ck.it.exception.BusinessException;
import com.ck.nova.nova_wms.dto.CargoOwnerFetchDto;
import com.ck.nova.nova_wms.entity.WmsCargoOwners;
import com.ck.nova.nova_wms.mapper.WmsCargoOwnersMapper;
import com.ck.nova.nova_wms.service.WmsCargoOwnersService;
import com.ck.nova.nova_wms.vo.CargoOwnerFetchVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liang-ht
 * @description 针对表【wms_cargo_owners】的数据库操作Service实现
 * @createDate 2026-11-27 20:28:35
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class WmsCargoOwnersServiceImpl extends ServiceImpl<WmsCargoOwnersMapper, WmsCargoOwners>
		implements WmsCargoOwnersService {

	private final WmsCargoOwnersMapper wmsCargoOwnersMapper;

	@Override
	public List<CargoOwnerFetchVo> fetchCargoOwner(CargoOwnerFetchDto dto) {
		if (dto == null) {
			throw new BusinessException(ResultCode.PARAM_ERROR);
		}
		LambdaQueryWrapper<WmsCargoOwners> wrapper = new LambdaQueryWrapper<>();
		if (StrUtil.isNotBlank(dto.ownerName())) {
			wrapper.eq(WmsCargoOwners::getOwnerName, dto.ownerName());
		}
		if (StrUtil.isNotBlank(dto.sysOrgCode())) {
			wrapper.eq(WmsCargoOwners::getSysOrgCode, dto.sysOrgCode());
		}

		List<WmsCargoOwners> wmsCargoOwners = this.wmsCargoOwnersMapper.selectList(wrapper);
		return this.toCargoOwnerVo(wmsCargoOwners);
	}


	private List<CargoOwnerFetchVo> toCargoOwnerVo(List<WmsCargoOwners> list) {
		List<CargoOwnerFetchVo> result = new ArrayList<>();
		if (list == null || list.isEmpty()) {
			throw new BusinessException(ResultCode.BUSINESS_ERROR);
		}

		CargoOwnerFetchVo cargoOwnerFetchVo = null;
		for (WmsCargoOwners wmsCargoOwner : list) {
			cargoOwnerFetchVo = new CargoOwnerFetchVo();
			BeanUtil.copyProperties(wmsCargoOwner, cargoOwnerFetchVo);
			result.add(cargoOwnerFetchVo);
		}
		return result;
	}
}




