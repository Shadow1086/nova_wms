package com.ck.nova.nova_wms.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.dto.CargoOwnerFetchDto;
import com.ck.nova.nova_wms.entity.WmsCargoOwners;
import com.ck.nova.nova_wms.vo.CargoOwnerFetchVo;

import java.util.List;

/**
 * 货主信息 Service
 */
public interface WmsCargoOwnersService extends IService<WmsCargoOwners> {

    Result<Result.PageData<CargoOwnerFetchVo>> fetchCargoOwner(CargoOwnerFetchDto dto);

    List<CargoOwnerFetchVo> listOptions(String status);

    WmsCargoOwners createCargoOwner(WmsCargoOwners owner);

    WmsCargoOwners updateCargoOwner(String id, WmsCargoOwners owner);

    void deleteCargoOwner(String id);
}
