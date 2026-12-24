package com.ck.nova.nova_wms.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ck.it.constant.ResultCode;
import com.ck.it.exception.BusinessException;
import com.ck.it.result.Result;
import com.ck.nova.nova_wms.config.AuthContext;
import com.ck.nova.nova_wms.dto.InboundConfirmDto;
import com.ck.nova.nova_wms.dto.InboundOrderSaveDto;
import com.ck.nova.nova_wms.entity.WmsInventory;
import com.ck.nova.nova_wms.entity.WmsInventoryTrans;
import com.ck.nova.nova_wms.entity.WmsProducts;
import com.ck.nova.nova_wms.entity.WmsStockInOrderItems;
import com.ck.nova.nova_wms.entity.WmsStockInOrders;
import com.ck.nova.nova_wms.mapper.WmsInventoryMapper;
import com.ck.nova.nova_wms.mapper.WmsInventoryTransMapper;
import com.ck.nova.nova_wms.mapper.WmsProductsMapper;
import com.ck.nova.nova_wms.mapper.WmsStockInOrderItemsMapper;
import com.ck.nova.nova_wms.mapper.WmsStockInOrdersMapper;
import com.ck.nova.nova_wms.service.InboundOrderService;
import com.ck.nova.nova_wms.vo.InboundOrderDetailVo;
import com.ck.nova.nova_wms.vo.InboundOrderItemVo;
import com.ck.nova.nova_wms.vo.InboundOrderVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 精简入库业务 Service 实现
 */
@Service
@RequiredArgsConstructor
public class InboundOrderServiceImpl implements InboundOrderService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String DEFAULT_LOCATION = "A-01-01";
    private static final DateTimeFormatter ORDER_NO_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter BATCH_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter SPACE_DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final WmsStockInOrdersMapper ordersMapper;
    private final WmsStockInOrderItemsMapper itemsMapper;
    private final WmsProductsMapper productsMapper;
    private final WmsInventoryMapper inventoryMapper;
    private final WmsInventoryTransMapper transMapper;

    @Override
    public Result.PageData<InboundOrderVo> pageOrders(int pageNo, int pageSize, String keyword,
                                                      String warehouseId, String ownerId,
                                                      String categoryId, String productName,
                                                      String status, String startTime, String endTime) {
        LocalDateTime start = parseDateTime(startTime, false);
        LocalDateTime end = parseDateTime(endTime, true);
        IPage<InboundOrderVo> page = ordersMapper.selectInboundOrderPage(
                new Page<>(pageNo, pageSize),
                StrUtil.trimToNull(keyword),
                StrUtil.trimToNull(warehouseId),
                StrUtil.trimToNull(ownerId),
                StrUtil.trimToNull(categoryId),
                StrUtil.trimToNull(productName),
                StrUtil.trimToNull(status),
                start,
                end
        );
        return Result.okPage(page.getRecords(), page.getTotal()).getData();
    }

    @Override
    public InboundOrderDetailVo getOrderDetail(String id) {
        InboundOrderVo header = ordersMapper.selectInboundOrderById(id);
        if (header == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "入库单不存在");
        }
        List<InboundOrderItemVo> items = ordersMapper.selectInboundOrderItems(id);
        InboundOrderDetailVo detail = new InboundOrderDetailVo();
        BeanUtil.copyProperties(header, detail);
        detail.setItems(items);
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InboundOrderDetailVo createOrder(InboundOrderSaveDto dto) {
        validateSaveDto(dto);
        Map<String, WmsProducts> productMap = loadAndValidateProducts(dto.getItems());

        String operator = AuthContext.getUsernameOrDefault();
        LocalDateTime now = LocalDateTime.now();

        WmsStockInOrders order = new WmsStockInOrders();
        order.setOrderNumber("IN" + now.format(ORDER_NO_TIME) + RandomUtil.randomNumbers(4));
        order.setOrderType(StrUtil.isNotBlank(dto.getOrderType()) ? dto.getOrderType().trim() : "PURCHASE_IN");
        order.setSourceNumber(StrUtil.trimToNull(dto.getSourceNumber()));
        order.setWarehouseId(dto.getWarehouseId().trim());
        order.setOwnerId(dto.getOwnerId().trim());
        order.setExpectedArrivalTime(dto.getExpectedArrivalTime() != null ? dto.getExpectedArrivalTime() : now);
        order.setStatus(STATUS_PENDING);
        order.setRemarks(StrUtil.trimToNull(dto.getRemarks()));
        order.setTotalExpectedQuantity(0);
        order.setTotalReceivedQuantity(0);
        order.setTotalShelvedQuantity(0);
        order.setTotalDefectiveQuantity(0);
        order.setTenantId(0);
        order.setCreateBy(operator);
        order.setCreateTime(now);
        ordersMapper.insert(order);

        int totalQty = insertItems(order.getId(), dto.getItems(), productMap, operator, now);
        order.setTotalExpectedQuantity(totalQty);
        ordersMapper.updateById(order);

        return getOrderDetail(order.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InboundOrderDetailVo updateOrder(String id, InboundOrderSaveDto dto) {
        WmsStockInOrders existing = ordersMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "入库单不存在");
        }
        if (!STATUS_PENDING.equals(existing.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "仅待入库(PENDING)状态的入库单允许编辑");
        }
        validateSaveDto(dto);
        Map<String, WmsProducts> productMap = loadAndValidateProducts(dto.getItems());

        String operator = AuthContext.getUsernameOrDefault();
        LocalDateTime now = LocalDateTime.now();

        itemsMapper.delete(new LambdaQueryWrapper<WmsStockInOrderItems>()
                .eq(WmsStockInOrderItems::getOrderId, id));
        int totalQty = insertItems(id, dto.getItems(), productMap, operator, now);

        existing.setWarehouseId(dto.getWarehouseId().trim());
        existing.setOwnerId(dto.getOwnerId().trim());
        if (StrUtil.isNotBlank(dto.getOrderType())) {
            existing.setOrderType(dto.getOrderType().trim());
        }
        existing.setSourceNumber(StrUtil.trimToNull(dto.getSourceNumber()));
        if (dto.getExpectedArrivalTime() != null) {
            existing.setExpectedArrivalTime(dto.getExpectedArrivalTime());
        }
        existing.setRemarks(StrUtil.trimToNull(dto.getRemarks()));
        existing.setTotalExpectedQuantity(totalQty);
        existing.setUpdateBy(operator);
        existing.setUpdateTime(now);
        ordersMapper.updateById(existing);

        return getOrderDetail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(String id) {
        WmsStockInOrders existing = ordersMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "入库单不存在");
        }
        if (!STATUS_PENDING.equals(existing.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "仅待入库(PENDING)状态的入库单允许删除");
        }
        itemsMapper.delete(new LambdaQueryWrapper<WmsStockInOrderItems>()
                .eq(WmsStockInOrderItems::getOrderId, id));
        ordersMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InboundOrderDetailVo confirmOrder(String id, InboundConfirmDto dto) {
        WmsStockInOrders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "入库单不存在");
        }
        if (!STATUS_PENDING.equals(order.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "该入库单当前状态不支持确认入库: " + order.getStatus());
        }
        List<WmsStockInOrderItems> items = itemsMapper.selectList(
                new LambdaQueryWrapper<WmsStockInOrderItems>()
                        .eq(WmsStockInOrderItems::getOrderId, id));
        if (items == null || items.isEmpty()) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "入库单没有物资明细，无法确认入库");
        }

        LocalDateTime now = LocalDateTime.now();
        String operator = AuthContext.getUsernameOrDefault();
        String locationCode = (dto != null && StrUtil.isNotBlank(dto.getLocationCode()))
                ? dto.getLocationCode().trim() : DEFAULT_LOCATION;
        String batchNumber = (dto != null && StrUtil.isNotBlank(dto.getBatchNumber()))
                ? dto.getBatchNumber().trim() : "IN-" + now.format(BATCH_DATE);
        LocalDate expiryDate = dto != null ? dto.getExpiryDate() : null;

        int totalReceived = 0;
        for (WmsStockInOrderItems item : items) {
            int qty = item.getExpectedQuantity() != null ? item.getExpectedQuantity() : 0;
            if (qty <= 0) {
                continue;
            }
            totalReceived += qty;

            item.setReceivedQuantity(qty);
            item.setShelvedQuantity(qty);
            item.setStatus(STATUS_COMPLETED);
            item.setUpdateBy(operator);
            item.setUpdateTime(now);
            itemsMapper.updateById(item);

            // 按 (product_id, location_code, batch_number) 唯一键幂等增补库存
            WmsInventory inv = inventoryMapper.selectOne(new LambdaQueryWrapper<WmsInventory>()
                    .eq(WmsInventory::getProductId, item.getProductId())
                    .eq(WmsInventory::getLocationCode, locationCode)
                    .eq(WmsInventory::getBatchNumber, batchNumber));
            if (inv != null) {
                int oldStock = inv.getStockQuantity() != null ? inv.getStockQuantity() : 0;
                int oldAvail = inv.getAvailableQuantity() != null ? inv.getAvailableQuantity() : 0;
                inv.setStockQuantity(oldStock + qty);
                inv.setAvailableQuantity(oldAvail + qty);
                if (expiryDate != null && inv.getExpiryDate() == null) {
                    inv.setExpiryDate(expiryDate);
                }
                inv.setUpdateBy(operator);
                inv.setUpdateTime(now);
                inventoryMapper.updateById(inv);
            } else {
                WmsInventory newInv = new WmsInventory();
                newInv.setProductId(item.getProductId());
                newInv.setLocationCode(locationCode);
                newInv.setBatchNumber(batchNumber);
                newInv.setStockQuantity(qty);
                newInv.setAllocatedQuantity(0);
                newInv.setAvailableQuantity(qty);
                newInv.setStockInTime(now);
                newInv.setExpiryDate(expiryDate);
                newInv.setWarehouseId(order.getWarehouseId());
                newInv.setOwnerId(order.getOwnerId());
                newInv.setIsSellable("1");
                newInv.setTenantId(0);
                newInv.setCreateBy(operator);
                newInv.setCreateTime(now);
                inventoryMapper.insert(newInv);
            }

            // 写入 INBOUND 库存流水
            WmsInventoryTrans trans = new WmsInventoryTrans();
            trans.setProductId(item.getProductId());
            trans.setLocationCode(locationCode);
            trans.setBatchNumber(batchNumber);
            trans.setChangeQuantity(qty);
            trans.setTransactionType("INBOUND");
            trans.setReferenceNumber(order.getOrderNumber());
            trans.setRemarks("入库单确认入库");
            trans.setTransactionTime(now);
            trans.setTenantId(0);
            trans.setCreateBy(operator);
            trans.setCreateTime(now);
            transMapper.insert(trans);
        }

        order.setStatus(STATUS_COMPLETED);
        order.setTotalReceivedQuantity(totalReceived);
        order.setTotalShelvedQuantity(totalReceived);
        order.setUpdateBy(operator);
        order.setUpdateTime(now);
        ordersMapper.updateById(order);

        return getOrderDetail(id);
    }

    private void validateSaveDto(InboundOrderSaveDto dto) {
        if (dto == null || StrUtil.isBlank(dto.getWarehouseId()) || StrUtil.isBlank(dto.getOwnerId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "仓库和货主不能为空");
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "入库物资明细不能为空");
        }
        Set<String> seenProductIds = new HashSet<>();
        for (InboundOrderSaveDto.InboundItemDto item : dto.getItems()) {
            if (item == null || StrUtil.isBlank(item.getProductId())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "明细中的物资不能为空");
            }
            if (item.getExpectedQuantity() == null || item.getExpectedQuantity() <= 0) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "入库数量必须大于 0");
            }
            if (item.getUnitPrice() != null && item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "入库单价不能为负数");
            }
            if (!seenProductIds.add(item.getProductId().trim())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "同一入库单不能包含重复物资");
            }
        }
    }

    private Map<String, WmsProducts> loadAndValidateProducts(List<InboundOrderSaveDto.InboundItemDto> items) {
        Set<String> ids = new HashSet<>();
        for (InboundOrderSaveDto.InboundItemDto item : items) {
            ids.add(item.getProductId().trim());
        }
        List<WmsProducts> products = productsMapper.selectByIds(ids);
        Map<String, WmsProducts> map = new HashMap<>();
        for (WmsProducts p : products) {
            map.put(p.getId(), p);
        }
        for (String id : ids) {
            if (!map.containsKey(id)) {
                throw new BusinessException(ResultCode.NOT_FOUND, "物资不存在: " + id);
            }
        }
        return map;
    }

    private int insertItems(String orderId, List<InboundOrderSaveDto.InboundItemDto> itemDtos,
                            Map<String, WmsProducts> productMap, String operator, LocalDateTime now) {
        int totalQty = 0;
        for (InboundOrderSaveDto.InboundItemDto dto : itemDtos) {
            String productId = dto.getProductId().trim();
            WmsProducts product = productMap.get(productId);
            BigDecimal unitPrice = dto.getUnitPrice() != null
                    ? dto.getUnitPrice()
                    : (product.getUnitPrice() != null ? product.getUnitPrice() : BigDecimal.ZERO);
            BigDecimal amount = unitPrice
                    .multiply(BigDecimal.valueOf(dto.getExpectedQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            WmsStockInOrderItems item = new WmsStockInOrderItems();
            item.setOrderId(orderId);
            item.setProductId(productId);
            item.setExpectedQuantity(dto.getExpectedQuantity());
            item.setReceivedQuantity(0);
            item.setShelvedQuantity(0);
            item.setDefectiveQuantity(0);
            item.setUnitPrice(unitPrice);
            item.setAmount(amount);
            item.setRemarks(StrUtil.trimToNull(dto.getRemarks()));
            item.setStatus(STATUS_PENDING);
            item.setTenantId(0);
            item.setCreateBy(operator);
            item.setCreateTime(now);
            itemsMapper.insert(item);
            totalQty += dto.getExpectedQuantity();
        }
        return totalQty;
    }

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
