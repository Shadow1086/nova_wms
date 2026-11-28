package com.ck.nova.nova_wms.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.ck.nova.nova_wms.dto.CargoOwnerFetchDto;
import com.ck.nova.nova_wms.entity.WmsCargoOwners;
import com.ck.nova.nova_wms.vo.CargoOwnerFetchVo;

import java.util.List;

/**
* @author liang-ht
* @description 针对表【wms_cargo_owners】的数据库操作Service
* @createDate 2026-11-27 20:28:35
*/
public interface WmsCargoOwnersService extends IService<WmsCargoOwners> {

	List<CargoOwnerFetchVo> fetchCargoOwner(CargoOwnerFetchDto dto);
}
