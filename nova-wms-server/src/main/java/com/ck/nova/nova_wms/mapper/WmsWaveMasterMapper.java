package com.ck.nova.nova_wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ck.nova.nova_wms.entity.WmsWaveMaster;
import com.ck.nova.nova_wms.vo.WaveDetailVo;
import com.ck.nova.nova_wms.vo.WaveVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 波次主表 Mapper
 */
public interface WmsWaveMasterMapper extends BaseMapper<WmsWaveMaster> {

    IPage<WaveVo> selectWavePage(
            Page<WaveVo> page,
            @Param("keyword") String keyword,
            @Param("warehouseId") String warehouseId,
            @Param("status") String status);

    WaveVo selectWaveHeaderById(@Param("id") String id);

    List<WaveDetailVo.WaveOrderVo> selectWaveOrders(@Param("waveId") String waveId);

    List<WaveDetailVo.WaveSummaryVo> selectWaveSummaries(@Param("waveId") String waveId);
}
