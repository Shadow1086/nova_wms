package com.ck.nova.nova_wms.service;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ck.it.constant.ResultCode;
import com.ck.it.exception.BusinessException;
import com.ck.nova.nova_wms.config.AuthContext;
import com.ck.nova.nova_wms.dto.ShipmentCreateDto;
import com.ck.nova.nova_wms.entity.WmsInventory;
import com.ck.nova.nova_wms.entity.WmsInventoryTrans;
import com.ck.nova.nova_wms.entity.WmsOutOrders;
import com.ck.nova.nova_wms.entity.WmsOutOrdersAllocation;
import com.ck.nova.nova_wms.entity.WmsOutOrdersItems;
import com.ck.nova.nova_wms.entity.WmsShipment;
import com.ck.nova.nova_wms.entity.WmsShipmentDetail;
import com.ck.nova.nova_wms.mapper.WmsInventoryTransMapper;
import com.ck.nova.nova_wms.mapper.WmsOutOrdersAllocationMapper;
import com.ck.nova.nova_wms.mapper.WmsOutOrdersItemsMapper;
import com.ck.nova.nova_wms.mapper.WmsOutOrdersMapper;
import com.ck.nova.nova_wms.mapper.WmsShipmentDetailMapper;
import com.ck.nova.nova_wms.mapper.WmsShipmentMapper;
import com.ck.nova.nova_wms.vo.OutboundOrderDetailVo;
import com.ck.nova.nova_wms.vo.ShipmentVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 发货包裹管理与幂等交接出库服务（支持一单多包）
 */
@Service
@RequiredArgsConstructor
public class ShipmentManageService {

    private static final DateTimeFormatter NO_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Set<String> PACKABLE_ORDER_STATUSES = Set.of(
            "ALLOCATED", "PICKED", "SHORT_PICKED", "PARTIAL_SHIPPED");

    private final WmsShipmentMapper shipmentMapper;
    private final WmsShipmentDetailMapper shipmentDetailMapper;
    private final WmsOutOrdersMapper outOrdersMapper;
    private final WmsOutOrdersItemsMapper outOrdersItemsMapper;
    private final WmsOutOrdersAllocationMapper allocationMapper;
    private final WmsInventoryTransMapper inventoryTransMapper;

    /**
     * 分页查询发货包裹列表（含每包箱内商品明细）
     */
    public IPage<ShipmentVo> pageShipments(int pageNo, int pageSize, String keyword, String orderId, String status) {
        Page<ShipmentVo> page = new Page<>(Math.max(pageNo, 1), Math.max(pageSize, 1));
        IPage<ShipmentVo> result = shipmentMapper.selectShipmentPage(page, keyword, orderId, status);
        fillShipmentItems(result.getRecords());
        return result;
    }

    /**
     * 创建发货包裹（支持一单多包打包）
     */
    @Transactional(rollbackFor = Exception.class)
    public ShipmentVo createShipment(ShipmentCreateDto dto) {
        if (dto == null || !StringUtils.hasText(dto.getOrderId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "出库单ID不能为空");
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请至少添加一条装箱商品明细");
        }

        WmsOutOrders order = outOrdersMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "出库单不存在");
        }
        if (!PACKABLE_ORDER_STATUSES.contains(order.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT,
                    "出库单当前状态(" + order.getStatus() + ")不允许创建包裹，请先完成库存分配或拣货");
        }

        List<WmsOutOrdersItems> orderItems = outOrdersItemsMapper.selectList(
                new LambdaQueryWrapper<WmsOutOrdersItems>()
                        .eq(WmsOutOrdersItems::getOrderId, order.getId()));
        Map<String, WmsOutOrdersItems> itemById = orderItems.stream()
                .collect(Collectors.toMap(WmsOutOrdersItems::getId, i -> i));
        Map<String, WmsOutOrdersItems> itemBySku = new LinkedHashMap<>();
        for (WmsOutOrdersItems oi : orderItems) {
            itemBySku.putIfAbsent(oi.getSkuId(), oi);
        }

        // 先按出库单明细累计本次打包数量并校验上限
        Map<String, Integer> addPackByItemId = new LinkedHashMap<>();
        List<ResolvedPackLine> resolvedLines = new ArrayList<>();
        int totalPackageQty = 0;

        for (ShipmentCreateDto.ShipmentCreateItemDto line : dto.getItems()) {
            if (line == null || line.getQuantity() == null || line.getQuantity() <= 0) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "包裹商品数量必须大于 0");
            }
            WmsOutOrdersItems target = null;
            if (StringUtils.hasText(line.getOrderItemId())) {
                target = itemById.get(line.getOrderItemId());
            } else if (StringUtils.hasText(line.getSkuId())) {
                target = itemBySku.get(line.getSkuId());
            }
            if (target == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "未找到对应的出库单商品明细");
            }
            addPackByItemId.merge(target.getId(), line.getQuantity(), Integer::sum);
            resolvedLines.add(new ResolvedPackLine(target.getId(), target.getSkuId(), line.getQuantity()));
            totalPackageQty += line.getQuantity();
        }

        for (Map.Entry<String, Integer> entry : addPackByItemId.entrySet()) {
            WmsOutOrdersItems oi = itemById.get(entry.getKey());
            int packed = oi.getPackedQuantity() == null ? 0 : oi.getPackedQuantity();
            int picked = oi.getPickedQuantity() == null ? 0 : oi.getPickedQuantity();
            int allocated = oi.getAllocatedQuantity() == null ? 0 : oi.getAllocatedQuantity();
            int maxPackable = picked > 0 ? picked : allocated;
            if (packed + entry.getValue() > maxPackable) {
                throw new BusinessException(ResultCode.BUSINESS_ERROR,
                        String.format("装箱数量超出可打包上限：已打包 %d，本次 %d，最大可打包 %d",
                                packed, entry.getValue(), maxPackable));
            }
        }

        LocalDateTime now = LocalDateTime.now();
        String operator = AuthContext.getUsernameOrDefault();

        WmsShipment shipment = new WmsShipment();
        shipment.setShipmentNo("PKG" + now.format(NO_FMT) + RandomUtil.randomNumbers(3));
        shipment.setOrderId(order.getId());
        shipment.setWaveId(order.getWaveId());
        shipment.setShipmentType(StringUtils.hasText(dto.getShipmentType()) ? dto.getShipmentType() : "EXPRESS");
        shipment.setCarrierId(dto.getCarrierId());
        shipment.setTrackingNo(dto.getTrackingNo());
        shipment.setPackageCount(totalPackageQty);
        shipment.setToAddress(StringUtils.hasText(dto.getToAddress()) ? dto.getToAddress() : order.getShippingAddress());
        shipment.setContact(StringUtils.hasText(dto.getContact()) ? dto.getContact() : order.getContact());
        shipment.setStatus("PACKED");
        shipment.setPackerId(operator);
        shipment.setTenantId(0);
        shipment.setCreateBy(operator);
        shipment.setCreateTime(now);
        shipment.setUpdateBy(operator);
        shipment.setUpdateTime(now);
        shipmentMapper.insert(shipment);

        for (ResolvedPackLine line : resolvedLines) {
            WmsShipmentDetail detail = new WmsShipmentDetail();
            detail.setShipmentId(shipment.getId());
            detail.setOrderId(order.getId());
            detail.setOrderItemId(line.orderItemId);
            detail.setSkuId(line.skuId);
            detail.setQuantity(line.quantity);
            detail.setTenantId(0);
            detail.setCreateBy(operator);
            detail.setCreateTime(now);
            detail.setUpdateBy(operator);
            detail.setUpdateTime(now);
            shipmentDetailMapper.insert(detail);
        }

        for (Map.Entry<String, Integer> entry : addPackByItemId.entrySet()) {
            WmsOutOrdersItems oi = itemById.get(entry.getKey());
            int packed = oi.getPackedQuantity() == null ? 0 : oi.getPackedQuantity();
            oi.setPackedQuantity(packed + entry.getValue());
            oi.setUpdateBy(operator);
            oi.setUpdateTime(now);
            outOrdersItemsMapper.updateById(oi);
        }

        return getShipmentVo(shipment.getId());
    }

    /**
     * 包裹发货交接（幂等）：实扣在库与已分配库存、写 OUTBOUND 库存流水，并按整单发货进度更新订单状态
     */
    @Transactional(rollbackFor = Exception.class)
    public ShipmentVo handoverShipment(String id) {
        // 加行锁保证并发交接严格幂等
        WmsShipment shipment = shipmentMapper.selectShipmentByIdForUpdate(id);
        if (shipment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "发货包裹不存在");
        }
        if ("SHIPPED".equals(shipment.getStatus())) {
            return getShipmentVo(id);
        }

        WmsOutOrders order = outOrdersMapper.selectById(shipment.getOrderId());
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "包裹关联的出库单不存在");
        }

        List<WmsShipmentDetail> details = shipmentDetailMapper.selectList(
                new LambdaQueryWrapper<WmsShipmentDetail>()
                        .eq(WmsShipmentDetail::getShipmentId, id)
                        .orderByAsc(WmsShipmentDetail::getCreateTime, WmsShipmentDetail::getId));
        if (details.isEmpty()) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "包裹无商品明细，无法交接发货");
        }

        List<WmsOutOrdersAllocation> allocations = allocationMapper.selectList(
                new LambdaQueryWrapper<WmsOutOrdersAllocation>()
                        .eq(WmsOutOrdersAllocation::getOrderId, order.getId())
                        .ne(WmsOutOrdersAllocation::getStatus, "CANCELLED")
                        .orderByAsc(WmsOutOrdersAllocation::getCreateTime, WmsOutOrdersAllocation::getId));

        LocalDateTime now = LocalDateTime.now();
        String operator = AuthContext.getUsernameOrDefault();

        for (WmsShipmentDetail detail : details) {
            int remaining = detail.getQuantity() == null ? 0 : detail.getQuantity();
            if (remaining <= 0) {
                continue;
            }
            List<WmsOutOrdersAllocation> matchedAllocs = allocations.stream()
                    .filter(a -> detail.getOrderItemId().equals(a.getOrderItemId()))
                    .collect(Collectors.toList());
            if (matchedAllocs.isEmpty()) {
                matchedAllocs = allocations.stream()
                        .filter(a -> detail.getSkuId().equals(a.getSkuId()))
                        .collect(Collectors.toList());
            }

            for (WmsOutOrdersAllocation alloc : matchedAllocs) {
                if (remaining <= 0) {
                    break;
                }
                WmsInventory inv = outOrdersMapper.selectInventoryByIdForUpdate(alloc.getInventoryId());
                if (inv == null) {
                    continue;
                }
                int stockQty = inv.getStockQuantity() == null ? 0 : inv.getStockQuantity();
                int allocQty = inv.getAllocatedQuantity() == null ? 0 : inv.getAllocatedQuantity();
                int canDeduct = Math.min(stockQty, allocQty);
                if (canDeduct <= 0) {
                    continue;
                }
                int deduct = Math.min(remaining, canDeduct);
                int updated = outOrdersMapper.deductInventoryForHandover(inv.getId(), deduct, operator, now);
                if (updated == 0) {
                    throw new BusinessException(ResultCode.CONFLICT, "库存实扣失败，请核对在库与已分配数量");
                }

                WmsInventoryTrans trans = new WmsInventoryTrans();
                trans.setProductId(detail.getSkuId());
                trans.setLocationCode(alloc.getLocationCode());
                trans.setContainerCode(alloc.getContainerCode());
                trans.setBatchNumber(alloc.getBatchNumber());
                trans.setChangeQuantity(-deduct);
                trans.setTransactionType("OUTBOUND");
                trans.setReferenceNumber(order.getOrderNo());
                trans.setRemarks("包裹交接出库:" + shipment.getShipmentNo());
                trans.setTransactionTime(now);
                trans.setTenantId(0);
                trans.setCreateBy(operator);
                trans.setCreateTime(now);
                trans.setUpdateBy(operator);
                trans.setUpdateTime(now);
                inventoryTransMapper.insert(trans);

                remaining -= deduct;
            }

            if (remaining > 0) {
                throw new BusinessException(ResultCode.BUSINESS_ERROR,
                        "交接扣减库存失败：库存不足或已分配数量不足，剩余未扣数量 " + remaining);
            }
        }

        shipment.setStatus("SHIPPED");
        shipment.setActualDeparture(now);
        shipment.setShipperId(operator);
        shipment.setUpdateBy(operator);
        shipment.setUpdateTime(now);
        shipmentMapper.updateById(shipment);

        // 判断整单是否已全部交接发货
        Integer shippedQtyObj = shipmentMapper.selectShippedQuantityByOrderId(order.getId());
        int totalShippedQty = shippedQtyObj == null ? 0 : shippedQtyObj;

        List<WmsOutOrdersItems> orderItems = outOrdersItemsMapper.selectList(
                new LambdaQueryWrapper<WmsOutOrdersItems>()
                        .eq(WmsOutOrdersItems::getOrderId, order.getId()));
        int targetQty = 0;
        for (WmsOutOrdersItems oi : orderItems) {
            int picked = oi.getPickedQuantity() == null ? 0 : oi.getPickedQuantity();
            int allocated = oi.getAllocatedQuantity() == null ? 0 : oi.getAllocatedQuantity();
            int expected = oi.getExpectedQuantity() == null ? 0 : oi.getExpectedQuantity();
            targetQty += picked > 0 ? picked : (allocated > 0 ? allocated : expected);
        }

        if (totalShippedQty >= targetQty && targetQty > 0) {
            order.setStatus("SHIPPED");
            order.setActualShipTime(now);
            for (WmsOutOrdersItems oi : orderItems) {
                oi.setStatus("SHIPPED");
                oi.setUpdateBy(operator);
                oi.setUpdateTime(now);
                outOrdersItemsMapper.updateById(oi);
            }
        } else {
            order.setStatus("PARTIAL_SHIPPED");
        }
        order.setUpdateBy(operator);
        order.setUpdateTime(now);
        outOrdersMapper.updateById(order);

        return getShipmentVo(id);
    }

    private ShipmentVo getShipmentVo(String id) {
        ShipmentVo vo = shipmentMapper.selectShipmentVoById(id);
        if (vo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "发货包裹不存在");
        }
        fillShipmentItems(Collections.singletonList(vo));
        return vo;
    }

    private void fillShipmentItems(List<ShipmentVo> shipments) {
        if (shipments == null || shipments.isEmpty()) {
            return;
        }
        List<String> ids = shipments.stream().map(ShipmentVo::getId).collect(Collectors.toList());
        List<Map<String, Object>> rawDetails = shipmentMapper.selectShipmentDetailsByShipmentIds(ids);
        Map<String, List<OutboundOrderDetailVo.ShipmentItemVo>> detailMap = new HashMap<>();
        for (Map<String, Object> row : rawDetails) {
            String sid = String.valueOf(row.get("shipmentId"));
            OutboundOrderDetailVo.ShipmentItemVo itemVo = new OutboundOrderDetailVo.ShipmentItemVo();
            itemVo.setSkuId(row.get("skuId") != null ? String.valueOf(row.get("skuId")) : null);
            itemVo.setProductCode(row.get("productCode") != null ? String.valueOf(row.get("productCode")) : null);
            itemVo.setProductName(row.get("productName") != null ? String.valueOf(row.get("productName")) : null);
            itemVo.setQuantity(row.get("quantity") != null ? ((Number) row.get("quantity")).intValue() : 0);
            detailMap.computeIfAbsent(sid, k -> new ArrayList<>()).add(itemVo);
        }
        for (ShipmentVo vo : shipments) {
            vo.setItems(detailMap.getOrDefault(vo.getId(), Collections.emptyList()));
        }
    }

    private static class ResolvedPackLine {
        final String orderItemId;
        final String skuId;
        final int quantity;

        ResolvedPackLine(String orderItemId, String skuId, int quantity) {
            this.orderItemId = orderItemId;
            this.skuId = skuId;
            this.quantity = quantity;
        }
    }
}
