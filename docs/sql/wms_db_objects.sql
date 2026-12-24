-- ============================================================================
-- 星辰 WMS 仓库管理系统（数据库课设）— 数据库编程对象与性能优化脚本
-- 包含：2 个存储函数、3 个业务视图、3 个完整性触发器、1 个统计存储过程、4 个高频联合索引
-- 适用版本：MySQL 8.4+，支持重复幂等执行，与后端 Java 事务逻辑零冲突
-- ============================================================================

USE `study_mysql`;

-- ----------------------------------------------------------------------------
-- 1. 存储函数（FUNCTION）
-- ----------------------------------------------------------------------------

DROP FUNCTION IF EXISTS `fn_inventory_warning_tag`;
DROP FUNCTION IF EXISTS `fn_get_available_stock`;

DELIMITER $$

-- 函数 1：根据可用数量与到期日返回库存预警等级
CREATE FUNCTION `fn_inventory_warning_tag`(
    p_available_qty INT,
    p_expiry_date DATE
) RETURNS VARCHAR(20)
    NOT DETERMINISTIC
    READS SQL DATA
BEGIN
    IF p_expiry_date IS NOT NULL AND p_expiry_date < CURDATE() THEN
        RETURN 'EXPIRED';
    END IF;
    IF p_expiry_date IS NOT NULL AND p_expiry_date <= DATE_ADD(CURDATE(), INTERVAL 30 DAY) THEN
        RETURN 'EXPIRING';
    END IF;
    IF COALESCE(p_available_qty, 0) <= 20 THEN
        RETURN 'LOW_STOCK';
    END IF;
    RETURN 'NORMAL';
END$$

-- 函数 2：计算指定仓库、货主、商品的当前合格可用库存总量（排除不可售与已过期批次）
CREATE FUNCTION `fn_get_available_stock`(
    p_warehouse_id VARCHAR(32),
    p_owner_id VARCHAR(32),
    p_product_id VARCHAR(32)
) RETURNS INT
    NOT DETERMINISTIC
    READS SQL DATA
BEGIN
    DECLARE v_total INT DEFAULT 0;
    SELECT COALESCE(SUM(COALESCE(`available_quantity`, 0)), 0)
    INTO v_total
    FROM `wms_inventory`
    WHERE `warehouse_id` = p_warehouse_id
      AND `owner_id` = p_owner_id
      AND `product_id` = p_product_id
      AND (`is_sellable` IS NULL OR `is_sellable` <> '0')
      AND (`expiry_date` IS NULL OR `expiry_date` >= CURDATE());
    RETURN v_total;
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 2. 业务视图（VIEW）
-- ----------------------------------------------------------------------------

-- 视图 1：库存全景与预警视图（联表仓库、货主、商品、物资类别 + 库存金额 + 预警等级）
CREATE OR REPLACE VIEW `v_inventory_overview` AS
SELECT
    i.`id` AS `inventory_id`,
    i.`warehouse_id`,
    w.`warehouse_code`,
    w.`warehouse_name`,
    i.`owner_id`,
    o.`owner_code`,
    o.`owner_name`,
    i.`product_id`,
    p.`product_code`,
    p.`product_name`,
    p.`product_barcode`,
    p.`product_spec`,
    p.`unit`,
    p.`unit_price`,
    p.`category_id`,
    c.`category_code`,
    c.`category_name`,
    i.`location_code`,
    i.`container_code`,
    i.`batch_number`,
    i.`stock_quantity`,
    COALESCE(i.`allocated_quantity`, 0) AS `allocated_quantity`,
    COALESCE(i.`available_quantity`, 0) AS `available_quantity`,
    ROUND(i.`stock_quantity` * COALESCE(p.`unit_price`, 0), 2) AS `stock_amount`,
    i.`is_sellable`,
    i.`stock_in_time`,
    i.`expiry_date`,
    `fn_inventory_warning_tag`(i.`available_quantity`, i.`expiry_date`) AS `warning_tag`
FROM `wms_inventory` i
LEFT JOIN `wms_products` p ON i.`product_id` = p.`id`
LEFT JOIN `wms_product_categories` c ON p.`category_id` = c.`id`
LEFT JOIN `wms_warehouses` w ON i.`warehouse_id` = w.`id`
LEFT JOIN `wms_cargo_owners` o ON i.`owner_id` = o.`id`;

-- 视图 2：出库明细宽表视图（支撑按月/季度/年/物资类别/物资名称多维统计）
CREATE OR REPLACE VIEW `v_outbound_detail` AS
SELECT
    oi.`id` AS `item_id`,
    o.`id` AS `order_id`,
    o.`order_no`,
    o.`order_type`,
    o.`status` AS `order_status`,
    o.`warehouse_id`,
    w.`warehouse_name`,
    o.`owner_id`,
    co.`owner_name`,
    oi.`sku_id` AS `product_id`,
    p.`product_code`,
    p.`product_name`,
    p.`category_id`,
    COALESCE(c.`category_code`, '') AS `category_code`,
    COALESCE(c.`category_name`, '未分类') AS `category_name`,
    oi.`expected_quantity`,
    COALESCE(oi.`allocated_quantity`, 0) AS `allocated_quantity`,
    COALESCE(oi.`picked_quantity`, 0) AS `picked_quantity`,
    COALESCE(oi.`packed_quantity`, 0) AS `packed_quantity`,
    oi.`unit_price`,
    oi.`amount`,
    COALESCE(o.`actual_ship_time`, o.`create_time`) AS `biz_time`,
    DATE_FORMAT(COALESCE(o.`actual_ship_time`, o.`create_time`), '%Y') AS `stat_year`,
    CONCAT(YEAR(COALESCE(o.`actual_ship_time`, o.`create_time`)), '-Q', QUARTER(COALESCE(o.`actual_ship_time`, o.`create_time`))) AS `stat_quarter`,
    DATE_FORMAT(COALESCE(o.`actual_ship_time`, o.`create_time`), '%Y-%m') AS `stat_month`
FROM `wms_out_orders_items` oi
INNER JOIN `wms_out_orders` o ON oi.`order_id` = o.`id`
LEFT JOIN `wms_products` p ON oi.`sku_id` = p.`id`
LEFT JOIN `wms_product_categories` c ON p.`category_id` = c.`id`
LEFT JOIN `wms_warehouses` w ON o.`warehouse_id` = w.`id`
LEFT JOIN `wms_cargo_owners` co ON o.`owner_id` = co.`id`;

-- 视图 3：入库明细宽表视图（支撑入库多维统计与对账）
CREATE OR REPLACE VIEW `v_inbound_detail` AS
SELECT
    ii.`id` AS `item_id`,
    o.`id` AS `order_id`,
    o.`order_number`,
    o.`order_type`,
    o.`status` AS `order_status`,
    o.`warehouse_id`,
    w.`warehouse_name`,
    o.`owner_id`,
    co.`owner_name`,
    ii.`product_id`,
    p.`product_code`,
    p.`product_name`,
    p.`category_id`,
    COALESCE(c.`category_code`, '') AS `category_code`,
    COALESCE(c.`category_name`, '未分类') AS `category_name`,
    ii.`expected_quantity`,
    COALESCE(ii.`received_quantity`, 0) AS `received_quantity`,
    ii.`unit_price`,
    ii.`amount`,
    o.`create_time` AS `biz_time`,
    DATE_FORMAT(o.`create_time`, '%Y') AS `stat_year`,
    CONCAT(YEAR(o.`create_time`), '-Q', QUARTER(o.`create_time`)) AS `stat_quarter`,
    DATE_FORMAT(o.`create_time`, '%Y-%m') AS `stat_month`
FROM `wms_stock_in_order_items` ii
INNER JOIN `wms_stock_in_orders` o ON ii.`order_id` = o.`id`
LEFT JOIN `wms_products` p ON ii.`product_id` = p.`id`
LEFT JOIN `wms_product_categories` c ON p.`category_id` = c.`id`
LEFT JOIN `wms_warehouses` w ON o.`warehouse_id` = w.`id`
LEFT JOIN `wms_cargo_owners` co ON o.`owner_id` = co.`id`;

-- ----------------------------------------------------------------------------
-- 3. 完整性校验触发器（TRIGGER）
--    说明：仅做数据库级防超卖与金额兜底校验，不重复扣库存或写流水，与 Java 事务零冲突
-- ----------------------------------------------------------------------------

DROP TRIGGER IF EXISTS `trg_inventory_prevent_negative`;
DROP TRIGGER IF EXISTS `trg_out_item_auto_amount_ins`;
DROP TRIGGER IF EXISTS `trg_out_item_auto_amount_upd`;

DELIMITER $$

-- 触发器 1：数据库级防负库存/防超卖拦截
CREATE TRIGGER `trg_inventory_prevent_negative`
BEFORE UPDATE ON `wms_inventory`
FOR EACH ROW
BEGIN
    IF NEW.`stock_quantity` < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '库存完整性校验失败：在库数量(stock_quantity)不能小于0';
    END IF;
    IF COALESCE(NEW.`allocated_quantity`, 0) < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '库存完整性校验失败：已分配数量(allocated_quantity)不能小于0';
    END IF;
    IF COALESCE(NEW.`available_quantity`, 0) < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '库存完整性校验失败：可用数量(available_quantity)不能小于0，禁止超卖';
    END IF;
END$$

-- 触发器 2：出库明细新增时非负校验并自动兜底计算金额
CREATE TRIGGER `trg_out_item_auto_amount_ins`
BEFORE INSERT ON `wms_out_orders_items`
FOR EACH ROW
BEGIN
    SET NEW.`unit_price` = COALESCE(NEW.`unit_price`, 0.00);
    IF NEW.`unit_price` < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '出库明细单价不能为负数';
    END IF;
    IF COALESCE(NEW.`expected_quantity`, 0) < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '出库明细数量不能为负数';
    END IF;
    SET NEW.`amount` = ROUND(COALESCE(NEW.`expected_quantity`, 0) * NEW.`unit_price`, 2);
END$$

-- 触发器 3：出库明细更新时非负校验并自动重算金额
CREATE TRIGGER `trg_out_item_auto_amount_upd`
BEFORE UPDATE ON `wms_out_orders_items`
FOR EACH ROW
BEGIN
    SET NEW.`unit_price` = COALESCE(NEW.`unit_price`, 0.00);
    IF NEW.`unit_price` < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '出库明细单价不能为负数';
    END IF;
    IF COALESCE(NEW.`expected_quantity`, 0) < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '出库明细数量不能为负数';
    END IF;
    SET NEW.`amount` = ROUND(COALESCE(NEW.`expected_quantity`, 0) * NEW.`unit_price`, 2);
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 4. 统计存储过程（PROCEDURE）
-- ----------------------------------------------------------------------------

DROP PROCEDURE IF EXISTS `sp_outbound_summary`;

DELIMITER $$

-- 存储过程：按月 / 季度 / 年 / 物资种类 / 物资名称统计出库数量与金额
CREATE PROCEDURE `sp_outbound_summary`(
    IN p_dimension VARCHAR(20),
    IN p_start_date DATE,
    IN p_end_date DATE
)
BEGIN
    DECLARE v_dim VARCHAR(20);
    SET v_dim = UPPER(COALESCE(NULLIF(TRIM(p_dimension), ''), 'MONTH'));

    IF v_dim = 'MONTH' THEN
        SELECT `stat_month` AS `label`,
               `stat_month` AS `code`,
               COALESCE(SUM(`expected_quantity`), 0) AS `quantity`,
               COALESCE(ROUND(SUM(`amount`), 2), 0.00) AS `amount`,
               COUNT(DISTINCT `order_id`) AS `orderCount`
        FROM `v_outbound_detail`
        WHERE `order_status` <> 'CANCELLED'
          AND (p_start_date IS NULL OR DATE(`biz_time`) >= p_start_date)
          AND (p_end_date IS NULL OR DATE(`biz_time`) <= p_end_date)
        GROUP BY `stat_month`
        ORDER BY `stat_month` ASC;
    ELSEIF v_dim = 'QUARTER' THEN
        SELECT `stat_quarter` AS `label`,
               `stat_quarter` AS `code`,
               COALESCE(SUM(`expected_quantity`), 0) AS `quantity`,
               COALESCE(ROUND(SUM(`amount`), 2), 0.00) AS `amount`,
               COUNT(DISTINCT `order_id`) AS `orderCount`
        FROM `v_outbound_detail`
        WHERE `order_status` <> 'CANCELLED'
          AND (p_start_date IS NULL OR DATE(`biz_time`) >= p_start_date)
          AND (p_end_date IS NULL OR DATE(`biz_time`) <= p_end_date)
        GROUP BY `stat_quarter`
        ORDER BY `stat_quarter` ASC;
    ELSEIF v_dim = 'YEAR' THEN
        SELECT `stat_year` AS `label`,
               `stat_year` AS `code`,
               COALESCE(SUM(`expected_quantity`), 0) AS `quantity`,
               COALESCE(ROUND(SUM(`amount`), 2), 0.00) AS `amount`,
               COUNT(DISTINCT `order_id`) AS `orderCount`
        FROM `v_outbound_detail`
        WHERE `order_status` <> 'CANCELLED'
          AND (p_start_date IS NULL OR DATE(`biz_time`) >= p_start_date)
          AND (p_end_date IS NULL OR DATE(`biz_time`) <= p_end_date)
        GROUP BY `stat_year`
        ORDER BY `stat_year` ASC;
    ELSEIF v_dim = 'CATEGORY' THEN
        SELECT `category_name` AS `label`,
               `category_code` AS `code`,
               COALESCE(SUM(`expected_quantity`), 0) AS `quantity`,
               COALESCE(ROUND(SUM(`amount`), 2), 0.00) AS `amount`,
               COUNT(DISTINCT `order_id`) AS `orderCount`
        FROM `v_outbound_detail`
        WHERE `order_status` <> 'CANCELLED'
          AND (p_start_date IS NULL OR DATE(`biz_time`) >= p_start_date)
          AND (p_end_date IS NULL OR DATE(`biz_time`) <= p_end_date)
        GROUP BY `category_name`, `category_code`
        ORDER BY `amount` DESC, `quantity` DESC;
    ELSE
        SELECT COALESCE(`product_name`, `product_id`) AS `label`,
               COALESCE(`product_code`, '') AS `code`,
               COALESCE(SUM(`expected_quantity`), 0) AS `quantity`,
               COALESCE(ROUND(SUM(`amount`), 2), 0.00) AS `amount`,
               COUNT(DISTINCT `order_id`) AS `orderCount`
        FROM `v_outbound_detail`
        WHERE `order_status` <> 'CANCELLED'
          AND (p_start_date IS NULL OR DATE(`biz_time`) >= p_start_date)
          AND (p_end_date IS NULL OR DATE(`biz_time`) <= p_end_date)
        GROUP BY `product_id`, `product_name`, `product_code`
        ORDER BY `amount` DESC, `quantity` DESC;
    END IF;
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 5. 高频查询联合索引（幂等创建）
-- ----------------------------------------------------------------------------

DROP PROCEDURE IF EXISTS `_tmp_ensure_index`;

DELIMITER $$
CREATE PROCEDURE `_tmp_ensure_index`(
    IN p_table VARCHAR(64),
    IN p_index VARCHAR(64),
    IN p_cols VARCHAR(255)
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM `information_schema`.`statistics`
        WHERE `table_schema` = DATABASE()
          AND `table_name` = p_table
          AND `index_name` = p_index
    ) THEN
        SET @ddl = CONCAT('CREATE INDEX `', p_index, '` ON `', p_table, '` (', p_cols, ')');
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL `_tmp_ensure_index`('wms_out_orders', 'idx_out_orders_wh_status_time', '`warehouse_id`, `status`, `create_time`');
CALL `_tmp_ensure_index`('wms_inventory_trans', 'idx_inv_trans_ref_time', '`reference_number`, `transaction_time`');
CALL `_tmp_ensure_index`('wms_stock_in_orders', 'idx_stock_in_wh_time', '`warehouse_id`, `create_time`');
CALL `_tmp_ensure_index`('wms_inventory', 'idx_inv_wh_owner_prod', '`warehouse_id`, `owner_id`, `product_id`');

DROP PROCEDURE IF EXISTS `_tmp_ensure_index`;
