-- 补充物资参考单价及出入库明细单价、金额字段，满足课设多维金额统计需求
USE `study_mysql`;

ALTER TABLE `wms_products`
    ADD COLUMN `unit_price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '参考单价(元)' AFTER `unit`;

ALTER TABLE `wms_stock_in_order_items`
    ADD COLUMN `unit_price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '入库单价(元)' AFTER `defective_quantity`,
    ADD COLUMN `amount` DECIMAL(12, 2) NOT NULL DEFAULT 0.00 COMMENT '明细金额(元)' AFTER `unit_price`;

ALTER TABLE `wms_out_orders_items`
    ADD COLUMN `unit_price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '出库单价(元)' AFTER `packed_quantity`,
    ADD COLUMN `amount` DECIMAL(12, 2) NOT NULL DEFAULT 0.00 COMMENT '明细金额(元)' AFTER `unit_price`;

-- 为存量商品生成确定性的示例参考单价（10.00 ~ 199.99 元），便于统计与演示
UPDATE `wms_products`
SET `unit_price` = ROUND(10 + (CRC32(`id`) % 19000) / 100, 2)
WHERE `unit_price` = 0.00;

-- 回填存量入库明细单价与金额（优先按实收数量，实收为 0 时按预期数量）
UPDATE `wms_stock_in_order_items` i
    JOIN `wms_products` p ON i.`product_id` = p.`id`
SET i.`unit_price` = p.`unit_price`,
    i.`amount` = ROUND(COALESCE(NULLIF(i.`received_quantity`, 0), i.`expected_quantity`, 0) * p.`unit_price`, 2)
WHERE i.`unit_price` = 0.00;

-- 回填存量出库明细单价与金额（按预期出库数量）
UPDATE `wms_out_orders_items` i
    JOIN `wms_products` p ON i.`sku_id` = p.`id`
SET i.`unit_price` = p.`unit_price`,
    i.`amount` = ROUND(COALESCE(i.`expected_quantity`, 0) * p.`unit_price`, 2)
WHERE i.`unit_price` = 0.00;
