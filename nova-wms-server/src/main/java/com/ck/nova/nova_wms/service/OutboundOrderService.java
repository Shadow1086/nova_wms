package com.ck.nova.nova_wms.service;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ck.it.constant.ResultCode;
import com.ck.it.exception.BusinessException;
import com.ck.nova.nova_wms.config.AuthContext;
import com.ck.nova.nova_wms.dto.OutboundOrderSaveDto;
import com.ck.nova.nova_wms.entity.WmsInventory;
import com.ck.nova.nova_wms.entity.WmsOutOrders;
import com.ck.nova.nova_wms.entity.WmsOutOrdersAllocation;
import com.ck.nova.nova_wms.entity.WmsOutOrdersItems;
import com.ck.nova.nova_wms.entity.WmsProducts;
import com.ck.nova.nova_wms.entity.WmsShipment;
import com.ck.nova.nova_wms.mapper.WmsOutOrdersAllocationMapper;
import com.ck.nova.nova_wms.mapper.WmsOutOrdersItemsMapper;
import com.ck.nova.nova_wms.mapper.WmsOutOrdersMapper;
import com.ck.nova.nova_wms.mapper.WmsProductsMapper;
import com.ck.nova.nova_wms.mapper.WmsShipmentMapper;
import com.ck.nova.nova_wms.vo.OutboundOrderDetailVo;
import com.ck.nova.nova_wms.vo.OutboundOrderVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 出库单管理与 FEFO 防超卖库存分配核心服务
 */
@Service
@RequiredArgsConstructor
public class OutboundOrderService {

    private static final DateTimeFormatter NO_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final WmsOutOrdersMapper outOrdersMapper;
    private final WmsOutOrdersItemsMapper outOrdersItemsMapper;
    private final WmsOutOrdersAllocationMapper allocationMapper;
    private final WmsProductsMapper productsMapper;
    private final WmsShipmentMapper shipmentMapper;

    /**
     * 分页查询出库单列表
     */
    public IPage<OutboundOrderVo> pageOrders(
            int pageNo,
            int pageSize,
            String keyword,
            String warehouseId,
            String ownerId,
            String categoryId,
            String productName,
            String status,
            String startTime,
            String endTime) {
        Page<OutboundOrderVo> page = new Page<>(Math.max(pageNo, 1), Math.max(pageSize, 1));
        LocalDateTime start = parseDateTime(startTime, false);
        LocalDateTime end = parseDateTime(endTime, true);
        return outOrdersMapper.selectOutboundOrderPage(
                page, keyword, warehouseId, ownerId, categoryId, productName, status, start, end);
    }

    /**
     * 查询出库单详情（含商品明细、FEFO分配明细、关联发货包裹）
     */
    public OutboundOrderDetailVo getOrderDetail(String id) {
        OutboundOrderVo header = outOrdersMapper.selectOutboundOrderHeaderById(id);
        if (header == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "出库单不存在");
        }
        OutboundOrderDetailVo detail = new OutboundOrderDetailVo();
        BeanUtils.copyProperties(header, detail);
        detail.setItems(outOrdersMapper.selectOrderItemsByOrderId(id));
        detail.setAllocations(outOrdersMapper.selectAllocationsByOrderId(id));
        detail.setShipments(loadOrderShipments(id));
        return detail;
    }

    /**
     * 新增出库单（严格校验可用库存，不足时禁止出库）
     */
    @Transactional(rollbackFor = Exception.class)
    public OutboundOrderDetailVo createOrder(OutboundOrderSaveDto dto) {
        Map<String, WmsProducts> productMap = validateSaveDtoAndStock(dto);

        LocalDateTime now = LocalDateTime.now();
        String operator = AuthContext.getUsernameOrDefault();

        int totalQuantity = dto.getItems().stream()
                .mapToInt(OutboundOrderSaveDto.OutboundOrderItemDto::getExpectedQuantity)
                .sum();
        Set<String> distinctSkus = dto.getItems().stream()
                .map(OutboundOrderSaveDto.OutboundOrderItemDto::getSkuId)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        WmsOutOrders order = new WmsOutOrders();
        order.setOrderNo("OUT" + now.format(NO_FMT) + RandomUtil.randomNumbers(4));
        order.setOrderType(StringUtils.hasText(dto.getOrderType()) ? dto.getOrderType() : "SALE_OUT");
        order.setOrderSource(StringUtils.hasText(dto.getOrderSource()) ? dto.getOrderSource() : "MANUAL");
        order.setOrderSourceNo(dto.getOrderSourceNo());
        order.setWarehouseId(dto.getWarehouseId());
        order.setOwnerId(dto.getOwnerId());
        order.setConsignee(dto.getConsignee());
        order.setContact(dto.getContact());
        order.setShippingAddress(dto.getShippingAddress());
        order.setExpectedShipTime(parseDateTime(dto.getExpectedShipTime(), false));
        order.setTotalQuantity(totalQuantity);
        order.setTotalSku(distinctSkus.size());
        order.setStatus("PENDING");
        order.setRemark(dto.getRemark());
        order.setCreatedWaybill("0");
        order.setTenantId(0);
        order.setCreateBy(operator);
        order.setCreateTime(now);
        order.setUpdateBy(operator);
        order.setUpdateTime(now);
        outOrdersMapper.insert(order);

        insertOrderItems(order.getId(), dto.getItems(), productMap, operator, now);
        return getOrderDetail(order.getId());
    }

    /**
     * 编辑出库单（仅 PENDING 状态可修改，重新校验可用库存）
     */
    @Transactional(rollbackFor = Exception.class)
    public OutboundOrderDetailVo updateOrder(String id, OutboundOrderSaveDto dto) {
        WmsOutOrders existing = outOrdersMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "出库单不存在");
        }
        if (!"PENDING".equals(existing.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "仅待分配(PENDING)状态的出库单允许编辑");
        }
        Map<String, WmsProducts> productMap = validateSaveDtoAndStock(dto);

        LocalDateTime now = LocalDateTime.now();
        String operator = AuthContext.getUsernameOrDefault();

        int totalQuantity = dto.getItems().stream()
                .mapToInt(OutboundOrderSaveDto.OutboundOrderItemDto::getExpectedQuantity)
                .sum();
        Set<String> distinctSkus = dto.getItems().stream()
                .map(OutboundOrderSaveDto.OutboundOrderItemDto::getSkuId)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        existing.setOrderType(StringUtils.hasText(dto.getOrderType()) ? dto.getOrderType() : existing.getOrderType());
        existing.setOrderSource(StringUtils.hasText(dto.getOrderSource()) ? dto.getOrderSource() : existing.getOrderSource());
        existing.setOrderSourceNo(dto.getOrderSourceNo());
        existing.setWarehouseId(dto.getWarehouseId());
        existing.setOwnerId(dto.getOwnerId());
        existing.setConsignee(dto.getConsignee());
        existing.setContact(dto.getContact());
        existing.setShippingAddress(dto.getShippingAddress());
        existing.setExpectedShipTime(parseDateTime(dto.getExpectedShipTime(), false));
        existing.setTotalQuantity(totalQuantity);
        existing.setTotalSku(distinctSkus.size());
        existing.setRemark(dto.getRemark());
        existing.setUpdateBy(operator);
        existing.setUpdateTime(now);
        outOrdersMapper.updateById(existing);

        outOrdersItemsMapper.delete(new LambdaQueryWrapper<WmsOutOrdersItems>()
                .eq(WmsOutOrdersItems::getOrderId, id));
        insertOrderItems(id, dto.getItems(), productMap, operator, now);
        return getOrderDetail(id);
    }

    /**
     * 删除出库单（仅 PENDING 或 CANCELLED 状态可删除）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(String id) {
        WmsOutOrders existing = outOrdersMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "出库单不存在");
        }
        if (!"PENDING".equals(existing.getStatus()) && !"CANCELLED".equals(existing.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "仅待分配(PENDING)或已取消(CANCELLED)状态的出库单允许删除");
        }
        allocationMapper.delete(new LambdaQueryWrapper<WmsOutOrdersAllocation>()
                .eq(WmsOutOrdersAllocation::getOrderId, id));
        outOrdersItemsMapper.delete(new LambdaQueryWrapper<WmsOutOrdersItems>()
                .eq(WmsOutOrdersItems::getOrderId, id));
        outOrdersMapper.deleteById(id);
    }

    /**
     * FEFO 库存分配（行锁 + 原子条件更新防并发超卖，不足则整单回滚）
     */
    @Transactional(rollbackFor = Exception.class)
    public OutboundOrderDetailVo allocateOrder(String id) {
        WmsOutOrders order = outOrdersMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "出库单不存在");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "仅待分配(PENDING)状态的出库单可执行库存分配");
        }
        List<WmsOutOrdersItems> items = outOrdersItemsMapper.selectList(
                new LambdaQueryWrapper<WmsOutOrdersItems>()
                        .eq(WmsOutOrdersItems::getOrderId, id)
                        .orderByAsc(WmsOutOrdersItems::getCreateTime, WmsOutOrdersItems::getId));
        if (items.isEmpty()) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "出库单无商品明细，无法分配库存");
        }

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        String operator = AuthContext.getUsernameOrDefault();

        for (WmsOutOrdersItems item : items) {
            int expectedQty = item.getExpectedQuantity() == null ? 0 : item.getExpectedQuantity();
            if (expectedQty <= 0) {
                continue;
            }
            List<WmsInventory> candidates = outOrdersMapper.selectEligibleInventoryForUpdate(
                    order.getWarehouseId(), order.getOwnerId(), item.getSkuId(), today);

            int remaining = expectedQty;
            int allocatedSum = 0;
            String firstBatch = null;
            LocalDate firstExpiry = null;

            for (WmsInventory inv : candidates) {
                if (remaining <= 0) {
                    break;
                }
                int avail = inv.getAvailableQuantity() == null ? 0 : inv.getAvailableQuantity();
                if (avail <= 0) {
                    continue;
                }
                int take = Math.min(remaining, avail);
                int updated = outOrdersMapper.allocateInventoryAtomic(inv.getId(), take, operator, now);
                if (updated == 0) {
                    throw new BusinessException(ResultCode.CONFLICT, "并发库存变动，请重试分配");
                }

                WmsOutOrdersAllocation allocation = new WmsOutOrdersAllocation();
                allocation.setOrderId(order.getId());
                allocation.setOrderItemId(item.getId());
                allocation.setSkuId(item.getSkuId());
                allocation.setLocationCode(inv.getLocationCode());
                allocation.setBatchNumber(inv.getBatchNumber());
                allocation.setContainerCode(inv.getContainerCode());
                allocation.setAllocatedQuantity(take);
                allocation.setPickedQuantity(0);
                allocation.setInventoryId(inv.getId());
                allocation.setStatus("ALLOCATED");
                allocation.setTenantId(0);
                allocation.setCreateBy(operator);
                allocation.setCreateTime(now);
                allocation.setUpdateBy(operator);
                allocation.setUpdateTime(now);
                allocationMapper.insert(allocation);

                if (firstBatch == null) {
                    firstBatch = inv.getBatchNumber();
                    firstExpiry = inv.getExpiryDate();
                }
                remaining -= take;
                allocatedSum += take;
            }

            if (remaining > 0) {
                WmsProducts product = productsMapper.selectById(item.getSkuId());
                String name = product != null ? product.getProductName() : item.getSkuId();
                throw new BusinessException(ResultCode.BUSINESS_ERROR,
                        String.format("商品【%s】合格可用库存不足，分配已回滚：需求数量 %d，当前可分配数量 %d，缺口 %d",
                                name, expectedQty, allocatedSum, remaining));
            }

            item.setAllocatedQuantity(allocatedSum);
            item.setBatchNumber(firstBatch);
            item.setExpiryDate(firstExpiry);
            item.setStatus("ALLOCATED");
            item.setUpdateBy(operator);
            item.setUpdateTime(now);
            outOrdersItemsMapper.updateById(item);
        }

        order.setStatus("ALLOCATED");
        order.setUpdateBy(operator);
        order.setUpdateTime(now);
        outOrdersMapper.updateById(order);
        return getOrderDetail(id);
    }

    /**
     * 取消出库单（若已分配则释放全部库存占用）
     */
    @Transactional(rollbackFor = Exception.class)
    public OutboundOrderDetailVo cancelOrder(String id) {
        WmsOutOrders order = outOrdersMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "出库单不存在");
        }
        String status = order.getStatus();
        if (!"PENDING".equals(status) && !"ALLOCATED".equals(status)) {
            throw new BusinessException(ResultCode.CONFLICT, "仅待分配(PENDING)或已分配(ALLOCATED)状态的出库单允许取消");
        }
        if ("ALLOCATED".equals(status) && StringUtils.hasText(order.getWaveId())) {
            throw new BusinessException(ResultCode.CONFLICT, "该出库单已加入波次，暂不允许直接取消");
        }

        LocalDateTime now = LocalDateTime.now();
        String operator = AuthContext.getUsernameOrDefault();

        if ("ALLOCATED".equals(status)) {
            List<WmsOutOrdersAllocation> allocations = allocationMapper.selectList(
                    new LambdaQueryWrapper<WmsOutOrdersAllocation>()
                            .eq(WmsOutOrdersAllocation::getOrderId, id)
                            .ne(WmsOutOrdersAllocation::getStatus, "CANCELLED"));
            for (WmsOutOrdersAllocation alloc : allocations) {
                int qty = alloc.getAllocatedQuantity() == null ? 0 : alloc.getAllocatedQuantity();
                if (qty > 0 && StringUtils.hasText(alloc.getInventoryId())) {
                    outOrdersMapper.releaseInventoryAtomic(alloc.getInventoryId(), qty, operator, now);
                }
                alloc.setStatus("CANCELLED");
                alloc.setUpdateBy(operator);
                alloc.setUpdateTime(now);
                allocationMapper.updateById(alloc);
            }
        }

        List<WmsOutOrdersItems> items = outOrdersItemsMapper.selectList(
                new LambdaQueryWrapper<WmsOutOrdersItems>()
                        .eq(WmsOutOrdersItems::getOrderId, id));
        for (WmsOutOrdersItems item : items) {
            item.setAllocatedQuantity(0);
            item.setStatus("CANCELLED");
            item.setUpdateBy(operator);
            item.setUpdateTime(now);
            outOrdersItemsMapper.updateById(item);
        }

        order.setStatus("CANCELLED");
        order.setUpdateBy(operator);
        order.setUpdateTime(now);
        outOrdersMapper.updateById(order);
        return getOrderDetail(id);
    }

    /**
     * 校验出库单入参与可用库存（禁止超库存下单）
     */
    private Map<String, WmsProducts> validateSaveDtoAndStock(OutboundOrderSaveDto dto) {
        if (dto == null || !StringUtils.hasText(dto.getWarehouseId()) || !StringUtils.hasText(dto.getOwnerId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "仓库和货主不能为空");
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请至少添加一条出库商品明细");
        }

        Map<String, Integer> skuRequiredMap = new LinkedHashMap<>();
        for (OutboundOrderSaveDto.OutboundOrderItemDto item : dto.getItems()) {
            if (item == null || !StringUtils.hasText(item.getSkuId())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "出库明细商品不能为空");
            }
            if (item.getExpectedQuantity() == null || item.getExpectedQuantity() <= 0) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "出库数量必须大于 0");
            }
            skuRequiredMap.merge(item.getSkuId(), item.getExpectedQuantity(), Integer::sum);
        }

        Map<String, WmsProducts> productMap = new HashMap<>();
        LocalDate today = LocalDate.now();
        for (Map.Entry<String, Integer> entry : skuRequiredMap.entrySet()) {
            String skuId = entry.getKey();
            int requiredQty = entry.getValue();
            WmsProducts product = productsMapper.selectById(skuId);
            if (product == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在：" + skuId);
            }
            productMap.put(skuId, product);

            Integer availObj = outOrdersMapper.selectEligibleAvailableQuantity(
                    dto.getWarehouseId(), dto.getOwnerId(), skuId, today);
            int availableQty = availObj == null ? 0 : availObj;
            if (availableQty < requiredQty) {
                throw new BusinessException(ResultCode.BUSINESS_ERROR,
                        String.format("商品【%s】可用库存不足，禁止出库：需求数量 %d，当前可用数量 %d",
                                product.getProductName(), requiredQty, availableQty));
            }
        }
        return productMap;
    }

    private void insertOrderItems(
            String orderId,
            List<OutboundOrderSaveDto.OutboundOrderItemDto> itemDtos,
            Map<String, WmsProducts> productMap,
            String operator,
            LocalDateTime now) {
        for (OutboundOrderSaveDto.OutboundOrderItemDto itemDto : itemDtos) {
            WmsProducts product = productMap.get(itemDto.getSkuId());
            BigDecimal unitPrice = itemDto.getUnitPrice();
            if (unitPrice == null) {
                unitPrice = (product != null && product.getUnitPrice() != null)
                        ? product.getUnitPrice()
                        : BigDecimal.ZERO;
            }
            BigDecimal amount = unitPrice
                    .multiply(BigDecimal.valueOf(itemDto.getExpectedQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            WmsOutOrdersItems item = new WmsOutOrdersItems();
            item.setOrderId(orderId);
            item.setSkuId(itemDto.getSkuId());
            item.setExpectedQuantity(itemDto.getExpectedQuantity());
            item.setAllocatedQuantity(0);
            item.setPickedQuantity(0);
            item.setPackedQuantity(0);
            item.setUnitPrice(unitPrice);
            item.setAmount(amount);
            item.setStatus("PENDING");
            item.setTenantId(0);
            item.setCreateBy(operator);
            item.setCreateTime(now);
            item.setUpdateBy(operator);
            item.setUpdateTime(now);
            outOrdersItemsMapper.insert(item);
        }
    }

    private List<OutboundOrderDetailVo.OrderShipmentVo> loadOrderShipments(String orderId) {
        List<WmsShipment> shipments = shipmentMapper.selectList(
                new LambdaQueryWrapper<WmsShipment>()
                        .eq(WmsShipment::getOrderId, orderId)
                        .orderByAsc(WmsShipment::getCreateTime, WmsShipment::getId));
        if (shipments.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> shipmentIds = shipments.stream().map(WmsShipment::getId).collect(Collectors.toList());
        List<Map<String, Object>> rawDetails = shipmentMapper.selectShipmentDetailsByShipmentIds(shipmentIds);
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

        List<OutboundOrderDetailVo.OrderShipmentVo> result = new ArrayList<>();
        for (WmsShipment s : shipments) {
            OutboundOrderDetailVo.OrderShipmentVo vo = new OutboundOrderDetailVo.OrderShipmentVo();
            vo.setId(s.getId());
            vo.setShipmentNo(s.getShipmentNo());
            vo.setTrackingNo(s.getTrackingNo());
            vo.setCarrierId(s.getCarrierId());
            vo.setStatus(s.getStatus());
            vo.setActualDeparture(s.getActualDeparture());
            vo.setItems(detailMap.getOrDefault(s.getId(), Collections.emptyList()));
            result.add(vo);
        }
        return result;
    }

    public static LocalDateTime parseDateTime(String text, boolean endOfDay) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        String trimmed = text.trim();
        try {
            if (trimmed.length() == 10) {
                LocalDate date = LocalDate.parse(trimmed, DATE_FMT);
                return endOfDay ? date.atTime(23, 59, 59) : date.atStartOfDay();
            }
            if (trimmed.contains("T")) {
                return LocalDateTime.parse(trimmed.length() > 19 ? trimmed.substring(0, 19) : trimmed);
            }
            return LocalDateTime.parse(trimmed, DT_FMT);
        } catch (Exception ex) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "时间格式不正确：" + text);
        }
    }
}
