package com.ck.nova.nova_wms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ck.it.constant.ResultCode;
import com.ck.it.exception.BusinessException;
import com.ck.nova.nova_wms.config.AuthContext;
import com.ck.nova.nova_wms.dto.WaveCreateDto;
import com.ck.nova.nova_wms.dto.WavePickDto;
import com.ck.nova.nova_wms.entity.WmsOutOrders;
import com.ck.nova.nova_wms.entity.WmsOutOrdersAllocation;
import com.ck.nova.nova_wms.entity.WmsOutOrdersItems;
import com.ck.nova.nova_wms.entity.WmsProducts;
import com.ck.nova.nova_wms.entity.WmsWaveMaster;
import com.ck.nova.nova_wms.entity.WmsWaveSkuSummary;
import com.ck.nova.nova_wms.mapper.WmsOutOrdersAllocationMapper;
import com.ck.nova.nova_wms.mapper.WmsOutOrdersItemsMapper;
import com.ck.nova.nova_wms.mapper.WmsOutOrdersMapper;
import com.ck.nova.nova_wms.mapper.WmsProductsMapper;
import com.ck.nova.nova_wms.mapper.WmsWaveMasterMapper;
import com.ck.nova.nova_wms.mapper.WmsWaveSkuSummaryMapper;
import com.ck.nova.nova_wms.vo.WaveDetailVo;
import com.ck.nova.nova_wms.vo.WaveVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 波次管理与短拣处理服务
 */
@Service
@RequiredArgsConstructor
public class WaveManageService {

    private static final DateTimeFormatter WAVE_NO_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final int WAVE_REMARK_MAX_LEN = 32;

    private final WmsWaveMasterMapper waveMasterMapper;
    private final WmsWaveSkuSummaryMapper waveSkuSummaryMapper;
    private final WmsOutOrdersMapper outOrdersMapper;
    private final WmsOutOrdersItemsMapper outOrdersItemsMapper;
    private final WmsOutOrdersAllocationMapper allocationMapper;
    private final WmsProductsMapper productsMapper;

    /**
     * 分页查询波次列表
     */
    public IPage<WaveVo> pageWaves(int pageNo, int pageSize, String keyword, String warehouseId, String status) {
        Page<WaveVo> page = new Page<>(Math.max(pageNo, 1), Math.max(pageSize, 1));
        return waveMasterMapper.selectWavePage(page, keyword, warehouseId, status);
    }

    /**
     * 查询波次详情（含关联订单与 SKU 拣货汇总）
     */
    public WaveDetailVo getWaveDetail(String id) {
        WaveVo header = waveMasterMapper.selectWaveHeaderById(id);
        if (header == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "波次不存在");
        }
        WaveDetailVo detail = new WaveDetailVo();
        BeanUtils.copyProperties(header, detail);
        detail.setOrders(waveMasterMapper.selectWaveOrders(id));
        detail.setSummaries(waveMasterMapper.selectWaveSummaries(id));
        return detail;
    }

    /**
     * 创建波次并按 (skuId, ownerId, locationCode, batchNumber) 汇总拣货任务
     */
    @Transactional(rollbackFor = Exception.class)
    public WaveDetailVo createWave(WaveCreateDto dto) {
        if (dto == null || !StringUtils.hasText(dto.getWarehouseId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "仓库不能为空");
        }
        if (dto.getOrderIds() == null || dto.getOrderIds().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请至少选择一张已分配的出库单");
        }
        List<String> orderIds = new ArrayList<>(new LinkedHashSet<>(dto.getOrderIds()));
        List<WmsOutOrders> orders = outOrdersMapper.selectBatchIds(orderIds);
        if (orders.size() != orderIds.size()) {
            throw new BusinessException(ResultCode.NOT_FOUND, "部分出库单不存在，请刷新后重试");
        }

        Map<String, WmsOutOrders> orderMap = new HashMap<>();
        for (WmsOutOrders order : orders) {
            if (!dto.getWarehouseId().equals(order.getWarehouseId())) {
                throw new BusinessException(ResultCode.BUSINESS_ERROR,
                        "出库单【" + order.getOrderNo() + "】不属于所选仓库，无法同波次作业");
            }
            if (!"ALLOCATED".equals(order.getStatus())) {
                throw new BusinessException(ResultCode.CONFLICT,
                        "出库单【" + order.getOrderNo() + "】当前状态不是已分配(ALLOCATED)，无法加入波次");
            }
            if (StringUtils.hasText(order.getWaveId())) {
                throw new BusinessException(ResultCode.CONFLICT,
                        "出库单【" + order.getOrderNo() + "】已归属其他波次，禁止重复组波");
            }
            orderMap.put(order.getId(), order);
        }

        List<WmsOutOrdersAllocation> allocations = allocationMapper.selectList(
                new LambdaQueryWrapper<WmsOutOrdersAllocation>()
                        .in(WmsOutOrdersAllocation::getOrderId, orderIds)
                        .eq(WmsOutOrdersAllocation::getStatus, "ALLOCATED")
                        .orderByAsc(WmsOutOrdersAllocation::getLocationCode, WmsOutOrdersAllocation::getId));
        if (allocations.isEmpty()) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "所选出库单无有效库存分配明细，无法创建波次");
        }

        // 按 (skuId, ownerId, locationCode, batchNumber) 聚合分配数量
        Map<String, SummaryAgg> aggMap = new LinkedHashMap<>();
        Set<String> skuSet = new HashSet<>();
        int totalQty = 0;

        for (WmsOutOrdersAllocation alloc : allocations) {
            WmsOutOrders order = orderMap.get(alloc.getOrderId());
            String ownerId = order != null ? order.getOwnerId() : "";
            String batch = alloc.getBatchNumber() == null ? "" : alloc.getBatchNumber();
            String key = buildSummaryKey(alloc.getSkuId(), ownerId, alloc.getLocationCode(), batch);

            SummaryAgg agg = aggMap.computeIfAbsent(key, k -> new SummaryAgg(
                    alloc.getSkuId(), ownerId, alloc.getLocationCode(), batch, alloc.getContainerCode()));
            int qty = alloc.getAllocatedQuantity() == null ? 0 : alloc.getAllocatedQuantity();
            agg.allocatedQuantity += qty;
            skuSet.add(alloc.getSkuId());
            totalQty += qty;
        }

        Map<String, String> barcodeMap = new HashMap<>();
        if (!skuSet.isEmpty()) {
            List<WmsProducts> products = productsMapper.selectBatchIds(skuSet);
            for (WmsProducts p : products) {
                barcodeMap.put(p.getId(), p.getProductBarcode());
            }
        }

        LocalDateTime now = LocalDateTime.now();
        String operator = AuthContext.getUsernameOrDefault();

        WmsWaveMaster wave = new WmsWaveMaster();
        wave.setWaveNo("WAVE" + now.format(WAVE_NO_FMT));
        wave.setWarehouseId(dto.getWarehouseId());
        wave.setWaveRuleId(StringUtils.hasText(dto.getWaveRuleId()) ? dto.getWaveRuleId() : "MANUAL");
        wave.setTotalOrders(orders.size());
        wave.setTotalItems(skuSet.size());
        wave.setTotalSkus(totalQty);
        wave.setPickedQuantity(0);
        wave.setSortingQuantity(0);
        wave.setSortingOrderQuantity(0);
        wave.setStatus("PENDING");
        wave.setRemark(truncate(dto.getRemark(), WAVE_REMARK_MAX_LEN));
        wave.setTenantId(0);
        wave.setCreateBy(operator);
        wave.setCreateTime(now);
        wave.setUpdateBy(operator);
        wave.setUpdateTime(now);
        waveMasterMapper.insert(wave);

        for (WmsOutOrders order : orders) {
            order.setWaveId(wave.getId());
            order.setUpdateBy(operator);
            order.setUpdateTime(now);
            outOrdersMapper.updateById(order);
        }

        for (SummaryAgg agg : aggMap.values()) {
            WmsWaveSkuSummary summary = new WmsWaveSkuSummary();
            summary.setWaveId(wave.getId());
            summary.setSkuId(agg.skuId);
            summary.setOwnerId(agg.ownerId);
            summary.setProductBarcode(barcodeMap.get(agg.skuId));
            summary.setLocationCode(agg.locationCode);
            summary.setBatchNumber(agg.batchNumber);
            summary.setContainerCode(agg.containerCode);
            summary.setAllocatedQuantity(agg.allocatedQuantity);
            summary.setPickedQuantity(0);
            summary.setStatus("PENDING");
            summary.setTenantId(0);
            summary.setCreateBy(operator);
            summary.setCreateTime(now);
            summary.setUpdateBy(operator);
            summary.setUpdateTime(now);
            waveSkuSummaryMapper.insert(summary);
        }

        return getWaveDetail(wave.getId());
    }

    /**
     * 波次拣货确认（支持正常拣货与短拣，同步分摊到订单分配与订单明细）
     */
    @Transactional(rollbackFor = Exception.class)
    public WaveDetailVo pickWave(String id, WavePickDto dto) {
        WmsWaveMaster wave = waveMasterMapper.selectById(id);
        if (wave == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "波次不存在");
        }
        if ("PICKED".equals(wave.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "该波次已完成拣货，无需重复操作");
        }
        if (dto == null || dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请提交拣货明细");
        }

        List<WmsWaveSkuSummary> summaries = waveSkuSummaryMapper.selectList(
                new LambdaQueryWrapper<WmsWaveSkuSummary>()
                        .eq(WmsWaveSkuSummary::getWaveId, id));
        Map<String, WmsWaveSkuSummary> summaryMap = summaries.stream()
                .collect(Collectors.toMap(WmsWaveSkuSummary::getId, s -> s));

        List<WmsOutOrders> waveOrders = outOrdersMapper.selectList(
                new LambdaQueryWrapper<WmsOutOrders>()
                        .eq(WmsOutOrders::getWaveId, id)
                        .orderByAsc(WmsOutOrders::getCreateTime, WmsOutOrders::getId));
        Map<String, WmsOutOrders> orderMap = waveOrders.stream()
                .collect(Collectors.toMap(WmsOutOrders::getId, o -> o));
        List<String> orderIds = waveOrders.stream().map(WmsOutOrders::getId).collect(Collectors.toList());

        List<WmsOutOrdersAllocation> allAllocations = orderIds.isEmpty()
                ? new ArrayList<>()
                : allocationMapper.selectList(
                        new LambdaQueryWrapper<WmsOutOrdersAllocation>()
                                .in(WmsOutOrdersAllocation::getOrderId, orderIds)
                                .ne(WmsOutOrdersAllocation::getStatus, "CANCELLED")
                                .orderByAsc(WmsOutOrdersAllocation::getCreateTime, WmsOutOrdersAllocation::getId));

        LocalDateTime now = LocalDateTime.now();
        String operator = AuthContext.getUsernameOrDefault();
        List<String> shortReasons = new ArrayList<>();

        for (WavePickDto.WavePickItemDto pickItem : dto.getItems()) {
            if (pickItem == null || !StringUtils.hasText(pickItem.getSummaryId())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "拣货汇总ID不能为空");
            }
            WmsWaveSkuSummary summary = summaryMap.get(pickItem.getSummaryId());
            if (summary == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "波次拣货汇总记录不存在：" + pickItem.getSummaryId());
            }
            int allocated = summary.getAllocatedQuantity() == null ? 0 : summary.getAllocatedQuantity();
            Integer pickedObj = pickItem.getPickedQuantity();
            if (pickedObj == null || pickedObj < 0 || pickedObj > allocated) {
                throw new BusinessException(ResultCode.PARAM_ERROR,
                        String.format("实拣数量必须在 0 ~ %d 之间", allocated));
            }
            int picked = pickedObj;
            boolean isShort = picked < allocated;
            summary.setPickedQuantity(picked);
            summary.setStatus(isShort ? "SHORT_PICKED" : "PICKED");
            summary.setUpdateBy(operator);
            summary.setUpdateTime(now);
            waveSkuSummaryMapper.updateById(summary);

            if (isShort && StringUtils.hasText(pickItem.getShortReason())) {
                shortReasons.add(pickItem.getShortReason().trim());
            }

            // 将实拣数量顺序分摊到关联的出库分配明细
            int remainingToDistribute = picked;
            for (WmsOutOrdersAllocation alloc : allAllocations) {
                WmsOutOrders order = orderMap.get(alloc.getOrderId());
                String ownerId = order != null ? order.getOwnerId() : "";
                if (Objects.equals(alloc.getSkuId(), summary.getSkuId())
                        && Objects.equals(ownerId, summary.getOwnerId())
                        && Objects.equals(alloc.getLocationCode(), summary.getLocationCode())
                        && Objects.equals(nullToEmpty(alloc.getBatchNumber()), nullToEmpty(summary.getBatchNumber()))) {
                    int allocQty = alloc.getAllocatedQuantity() == null ? 0 : alloc.getAllocatedQuantity();
                    int allocPicked = Math.min(remainingToDistribute, allocQty);
                    alloc.setPickedQuantity(allocPicked);
                    alloc.setStatus(allocPicked < allocQty ? "SHORT_PICKED" : "PICKED");
                    alloc.setUpdateBy(operator);
                    alloc.setUpdateTime(now);
                    allocationMapper.updateById(alloc);
                    remainingToDistribute -= allocPicked;
                }
            }
        }

        // 重新汇总每个出库单明细的 pickedQuantity
        Map<String, Integer> itemPickedMap = new HashMap<>();
        for (WmsOutOrdersAllocation alloc : allAllocations) {
            int p = alloc.getPickedQuantity() == null ? 0 : alloc.getPickedQuantity();
            itemPickedMap.merge(alloc.getOrderItemId(), p, Integer::sum);
        }

        boolean waveHasShort = summaries.stream().anyMatch(s -> {
            int a = s.getAllocatedQuantity() == null ? 0 : s.getAllocatedQuantity();
            int p = s.getPickedQuantity() == null ? 0 : s.getPickedQuantity();
            return p < a;
        });

        for (WmsOutOrders order : waveOrders) {
            List<WmsOutOrdersItems> items = outOrdersItemsMapper.selectList(
                    new LambdaQueryWrapper<WmsOutOrdersItems>()
                            .eq(WmsOutOrdersItems::getOrderId, order.getId()));
            boolean orderHasShort = false;
            for (WmsOutOrdersItems item : items) {
                int picked = itemPickedMap.getOrDefault(item.getId(), 0);
                int allocated = item.getAllocatedQuantity() == null ? 0 : item.getAllocatedQuantity();
                item.setPickedQuantity(picked);
                if (picked < allocated) {
                    item.setStatus("SHORT_PICKED");
                    orderHasShort = true;
                } else {
                    item.setStatus("PICKED");
                }
                item.setUpdateBy(operator);
                item.setUpdateTime(now);
                outOrdersItemsMapper.updateById(item);
            }
            order.setStatus((orderHasShort || waveHasShort) ? "SHORT_PICKED" : "PICKED");
            order.setUpdateBy(operator);
            order.setUpdateTime(now);
            outOrdersMapper.updateById(order);
        }

        int totalPicked = summaries.stream()
                .mapToInt(s -> s.getPickedQuantity() == null ? 0 : s.getPickedQuantity())
                .sum();
        wave.setPickedQuantity(totalPicked);
        wave.setStatus(waveHasShort ? "SHORT_PICKED" : "PICKED");
        if (waveHasShort) {
            String reasonText = shortReasons.isEmpty()
                    ? "短拣:" + operator
                    : "短拣:" + String.join(";", shortReasons);
            wave.setRemark(truncate(reasonText, WAVE_REMARK_MAX_LEN));
        }
        wave.setUpdateBy(operator);
        wave.setUpdateTime(now);
        waveMasterMapper.updateById(wave);

        return getWaveDetail(id);
    }

    private String buildSummaryKey(String skuId, String ownerId, String locationCode, String batchNumber) {
        return nullToEmpty(skuId) + "|" + nullToEmpty(ownerId) + "|" + nullToEmpty(locationCode) + "|" + nullToEmpty(batchNumber);
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String truncate(String text, int maxLen) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        String trimmed = text.trim();
        return trimmed.length() <= maxLen ? trimmed : trimmed.substring(0, maxLen);
    }

    private static class SummaryAgg {
        final String skuId;
        final String ownerId;
        final String locationCode;
        final String batchNumber;
        final String containerCode;
        int allocatedQuantity = 0;

        SummaryAgg(String skuId, String ownerId, String locationCode, String batchNumber, String containerCode) {
            this.skuId = skuId;
            this.ownerId = ownerId;
            this.locationCode = locationCode;
            this.batchNumber = batchNumber;
            this.containerCode = containerCode;
        }
    }
}
