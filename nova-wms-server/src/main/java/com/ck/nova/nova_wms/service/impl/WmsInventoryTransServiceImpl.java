package com.ck.nova.nova_wms.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ck.it.constant.ResultCode;
import com.ck.it.exception.BusinessException;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.entity.WmsInventoryTrans;
import com.ck.nova.nova_wms.mapper.WmsInventoryTransMapper;
import com.ck.nova.nova_wms.service.WmsInventoryTransService;
import com.ck.nova.nova_wms.vo.InventoryTransVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 库存流水 Service 实现
 */
@Service
@RequiredArgsConstructor
public class WmsInventoryTransServiceImpl extends ServiceImpl<WmsInventoryTransMapper, WmsInventoryTrans>
        implements WmsInventoryTransService {

    private static final DateTimeFormatter SPACE_DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final WmsInventoryTransMapper wmsInventoryTransMapper;

    @Override
    public Result.PageData<InventoryTransVo> pageTrans(int pageNo, int pageSize, String referenceNumber,
                                                       String productId, String keyword, String transactionType,
                                                       String batchNumber, String locationCode,
                                                       String startTime, String endTime) {
        LocalDateTime start = parseDateTime(startTime, false);
        LocalDateTime end = parseDateTime(endTime, true);

        IPage<InventoryTransVo> page = wmsInventoryTransMapper.selectTransPage(
                new Page<>(pageNo, pageSize),
                StrUtil.trimToNull(referenceNumber),
                StrUtil.trimToNull(productId),
                StrUtil.trimToNull(keyword),
                StrUtil.trimToNull(transactionType),
                StrUtil.trimToNull(batchNumber),
                StrUtil.trimToNull(locationCode),
                start,
                end
        );
        return Result.okPage(page.getRecords(), page.getTotal()).getData();
    }

    /**
     * 兼容解析 yyyy-MM-dd、yyyy-MM-dd HH:mm:ss 及 ISO-8601 日期时间字符串
     */
    private LocalDateTime parseDateTime(String raw, boolean endOfDay) {
        if (StrUtil.isBlank(raw)) {
            return null;
        }
        String text = raw.trim();
        try {
            if (text.length() == 10) {
                LocalDate date = LocalDate.parse(text);
                return endOfDay ? date.atTime(LocalTime.MAX) : date.atStartOfDay();
            }
            if (text.contains("T")) {
                return LocalDateTime.parse(text);
            }
            return LocalDateTime.parse(text, SPACE_DATETIME);
        } catch (DateTimeParseException ex) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "时间格式不正确: " + raw);
        }
    }
}
