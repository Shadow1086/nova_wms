-- =============================================================
-- 星辰 WMS 仓库管理系统 · 完整数据库建库与初始化脚本
-- 包含：16 张核心业务表 + 真实全状态测试数据 + 3 视图 + 2 函数 + 1 存储过程 + 3 触发器 + 联合索引
-- 适用版本：MySQL 8.0+
-- =============================================================

CREATE DATABASE IF NOT EXISTS `study_mysql` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `study_mysql`;

-- MySQL dump 10.13  Distrib 8.4.9, for Linux (aarch64)
--
-- Host: localhost    Database: study_mysql
-- ------------------------------------------------------
-- Server version	8.4.9

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Temporary view structure for view `v_inbound_detail`
--

DROP TABLE IF EXISTS `v_inbound_detail`;
/*!50001 DROP VIEW IF EXISTS `v_inbound_detail`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_inbound_detail` AS SELECT 
 1 AS `item_id`,
 1 AS `order_id`,
 1 AS `order_number`,
 1 AS `order_type`,
 1 AS `order_status`,
 1 AS `warehouse_id`,
 1 AS `warehouse_name`,
 1 AS `owner_id`,
 1 AS `owner_name`,
 1 AS `product_id`,
 1 AS `product_code`,
 1 AS `product_name`,
 1 AS `category_id`,
 1 AS `category_code`,
 1 AS `category_name`,
 1 AS `expected_quantity`,
 1 AS `received_quantity`,
 1 AS `unit_price`,
 1 AS `amount`,
 1 AS `biz_time`,
 1 AS `stat_year`,
 1 AS `stat_quarter`,
 1 AS `stat_month`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `v_inventory_overview`
--

DROP TABLE IF EXISTS `v_inventory_overview`;
/*!50001 DROP VIEW IF EXISTS `v_inventory_overview`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_inventory_overview` AS SELECT 
 1 AS `inventory_id`,
 1 AS `warehouse_id`,
 1 AS `warehouse_code`,
 1 AS `warehouse_name`,
 1 AS `owner_id`,
 1 AS `owner_code`,
 1 AS `owner_name`,
 1 AS `product_id`,
 1 AS `product_code`,
 1 AS `product_name`,
 1 AS `product_barcode`,
 1 AS `product_spec`,
 1 AS `unit`,
 1 AS `unit_price`,
 1 AS `category_id`,
 1 AS `category_code`,
 1 AS `category_name`,
 1 AS `location_code`,
 1 AS `container_code`,
 1 AS `batch_number`,
 1 AS `stock_quantity`,
 1 AS `allocated_quantity`,
 1 AS `available_quantity`,
 1 AS `stock_amount`,
 1 AS `is_sellable`,
 1 AS `stock_in_time`,
 1 AS `expiry_date`,
 1 AS `warning_tag`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `v_outbound_detail`
--

DROP TABLE IF EXISTS `v_outbound_detail`;
/*!50001 DROP VIEW IF EXISTS `v_outbound_detail`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_outbound_detail` AS SELECT 
 1 AS `item_id`,
 1 AS `order_id`,
 1 AS `order_no`,
 1 AS `order_type`,
 1 AS `order_status`,
 1 AS `warehouse_id`,
 1 AS `warehouse_name`,
 1 AS `owner_id`,
 1 AS `owner_name`,
 1 AS `product_id`,
 1 AS `product_code`,
 1 AS `product_name`,
 1 AS `category_id`,
 1 AS `category_code`,
 1 AS `category_name`,
 1 AS `expected_quantity`,
 1 AS `allocated_quantity`,
 1 AS `picked_quantity`,
 1 AS `packed_quantity`,
 1 AS `unit_price`,
 1 AS `amount`,
 1 AS `biz_time`,
 1 AS `stat_year`,
 1 AS `stat_quarter`,
 1 AS `stat_month`*/;
SET character_set_client = @saved_cs_client;

--
-- Table structure for table `wms_cargo_owners`
--

DROP TABLE IF EXISTS `wms_cargo_owners`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_cargo_owners` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `owner_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '货主编码',
  `owner_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '货主名称',
  `country` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '国家',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '城市',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '地址',
  `postal_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮编',
  `email` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '电话',
  `legal_person` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '法人代表',
  `contact_person` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系人电话',
  `license_number` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '许可证号码',
  `license_valid_date` date DEFAULT NULL COMMENT '许可证有效期',
  `license_attachment` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '许可证附件',
  `usci` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '统一社会信用代码',
  `business_license_attachment` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '营业执照附件路径',
  `settlement_currency` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '结算币种',
  `remarks` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '状态',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `wms_cargo_owners_unique1` (`owner_code`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_cargo_owners`
--

LOCK TABLES `wms_cargo_owners` WRITE;
/*!40000 ALTER TABLE `wms_cargo_owners` DISABLE KEYS */;
INSERT INTO `wms_cargo_owners` VALUES ('own-01','admin','2025-08-02 09:10:00',NULL,NULL,NULL,'OWN-QQ-001','清泉饮品供应链有限公司','中国','上海市','上海市青浦区华新镇物流园A区18号',NULL,'ops@qingquan-scm.cn','021-59781200',NULL,'陈志强','13816204511',NULL,NULL,NULL,NULL,NULL,NULL,'饮品重点大客户','1',0),('own-02','admin','2025-08-06 11:20:00',NULL,NULL,NULL,'OWN-HY-002','宏远精密机电配件有限公司','中国','深圳市','深圳市宝安区福海街道智能制造园B3栋',NULL,'supply@hongyuan-ind.cn','0755-27394410',NULL,'周明远','13923418820',NULL,NULL,NULL,NULL,NULL,NULL,'工业备件核心货主','1',0),('own-03','admin','2025-09-15 15:00:00',NULL,NULL,NULL,'OWN-JH-003','嘉禾乳业商贸有限公司','中国','北京市','北京市大兴区亦庄经济开发区荣华南路9号',NULL,'wms@jiahe-dairy.cn','010-67892311',NULL,'林晓梅','13601195532',NULL,NULL,NULL,NULL,NULL,NULL,'乳制品效期强管控','1',0),('own-04','admin','2025-10-08 10:05:00',NULL,NULL,NULL,'OWN-XT-004','星途日化科技有限公司','中国','杭州市','杭州市钱塘区下沙保税物流中心6号库',NULL,'service@xingtu-care.cn','0571-86913305',NULL,'赵文博','13758129044',NULL,NULL,NULL,NULL,NULL,NULL,'日化快消标准仓配','1',0);
/*!40000 ALTER TABLE `wms_cargo_owners` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_inventory`
--

DROP TABLE IF EXISTS `wms_inventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_inventory` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `product_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品id',
  `location_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '储位编码',
  `container_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '容器编码',
  `stock_quantity` int NOT NULL COMMENT '在库数量',
  `allocated_quantity` int DEFAULT NULL COMMENT '分配数量',
  `available_quantity` int DEFAULT NULL COMMENT '可用数量',
  `batch_number` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '批号 ',
  `stock_in_time` datetime NOT NULL COMMENT '入库时间',
  `expiry_date` date DEFAULT NULL COMMENT '保质期到期日',
  `owner_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '货主',
  `is_sellable` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '是否可售',
  `warehouse_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '仓库id',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `wms_inventory_unique01` (`product_id`,`location_code`,`batch_number`) USING BTREE,
  KEY `idx_inv_wh_owner_prod` (`warehouse_id`,`owner_id`,`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='库存表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_inventory`
--

LOCK TABLES `wms_inventory` WRITE;
/*!40000 ALTER TABLE `wms_inventory` DISABLE KEYS */;
INSERT INTO `wms_inventory` VALUES ('inv-01','admin','2026-07-15 10:00:00',NULL,NULL,NULL,'sku-01','A-01-01',NULL,45,18,27,'B20260715','2026-07-15 10:00:00','2027-01-10','own-01','1','wh-01',0),('inv-02','admin','2026-11-01 14:20:00',NULL,NULL,NULL,'sku-01','A-01-02',NULL,220,27,193,'B20261101','2026-11-01 14:20:00','2028-04-30','own-01','1','wh-01',0),('inv-03','admin','2026-01-15 11:00:00',NULL,NULL,NULL,'sku-02','A-02-01',NULL,18,0,18,'B20260115','2026-01-15 11:00:00','2027-01-15','own-01','1','wh-01',0),('inv-04','admin','2026-10-10 09:30:00',NULL,NULL,NULL,'sku-02','A-02-02',NULL,180,55,125,'B20261010','2026-10-10 09:30:00','2027-10-10','own-01','1','wh-01',0),('inv-05','admin','2026-08-20 15:00:00',NULL,NULL,NULL,'sku-03','A-03-01',NULL,320,75,245,'B20260820','2026-08-20 15:00:00','2028-08-19','own-01','1','wh-01',0),('inv-06','admin','2026-09-05 16:10:00',NULL,NULL,NULL,'sku-04','A-03-02',NULL,14,0,14,'B20260905','2026-09-05 16:10:00','2028-09-04','own-01','1','wh-01',0),('inv-07','admin','2026-06-18 10:40:00',NULL,NULL,NULL,'sku-11','B-01-01',NULL,150,16,134,'B20260618','2026-06-18 10:40:00','2029-06-17','own-04','1','wh-01',0),('inv-08','admin','2026-09-12 13:50:00',NULL,NULL,NULL,'sku-12','B-01-02',NULL,12,0,12,'B20260912','2026-09-12 13:50:00','2029-09-11','own-04','1','wh-01',0),('inv-09','admin','2026-05-10 09:00:00',NULL,NULL,NULL,'sku-07','C-01-01',NULL,140,32,108,'B20260510','2026-05-10 09:00:00',NULL,'own-02','1','wh-02',0),('inv-10','admin','2026-06-22 11:30:00',NULL,NULL,NULL,'sku-08','C-01-02',NULL,95,25,70,'B20260622','2026-06-22 11:30:00',NULL,'own-02','1','wh-02',0),('inv-11','admin','2026-07-30 14:00:00',NULL,NULL,NULL,'sku-09','C-02-01',NULL,160,25,135,'B20260730','2026-07-30 14:00:00',NULL,'own-02','1','wh-02',0),('inv-12','admin','2026-11-15 16:20:00',NULL,NULL,NULL,'sku-10','C-02-02',NULL,16,0,16,'B20261115','2026-11-15 16:20:00',NULL,'own-02','1','wh-02',0),('inv-13','admin','2026-05-01 08:40:00',NULL,NULL,NULL,'sku-05','D-01-01',NULL,25,0,25,'B20260501','2026-05-01 08:40:00','2026-10-28','own-03','0','wh-03',0),('inv-14','admin','2026-07-12 09:20:00',NULL,NULL,NULL,'sku-05','D-01-02',NULL,40,15,25,'B20260712','2026-07-12 09:20:00','2027-01-08','own-03','1','wh-03',0),('inv-15','admin','2026-11-20 10:15:00',NULL,NULL,NULL,'sku-05','D-01-03',NULL,190,25,165,'B20261120','2026-11-20 10:15:00','2027-05-19','own-03','1','wh-03',0),('inv-16','admin','2026-05-15 14:10:00',NULL,NULL,NULL,'sku-06','D-02-01',NULL,15,0,15,'B20260515','2026-05-15 14:10:00','2026-11-11','own-03','0','wh-03',0),('inv-17','admin','2026-10-25 15:30:00',NULL,NULL,NULL,'sku-06','D-02-02',NULL,135,20,115,'B20261025','2026-10-25 15:30:00','2027-04-23','own-03','1','wh-03',0),('inv-18','admin','2026-10-05 11:00:00',NULL,NULL,NULL,'sku-03','D-03-01',NULL,110,0,110,'B20261005','2026-10-05 11:00:00','2028-10-04','own-01','1','wh-03',0);
/*!40000 ALTER TABLE `wms_inventory` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 */ /*!50003 TRIGGER `trg_inventory_prevent_negative` BEFORE UPDATE ON `wms_inventory` FOR EACH ROW BEGIN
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
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `wms_inventory_trans`
--

DROP TABLE IF EXISTS `wms_inventory_trans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_inventory_trans` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `product_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品id',
  `location_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '储位编码',
  `container_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '容器编码',
  `change_quantity` int NOT NULL COMMENT '变更数量',
  `transaction_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '变更类型',
  `reference_number` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '关联单据号',
  `remarks` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `transaction_time` datetime NOT NULL COMMENT '变更时间',
  `batch_number` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '批次号',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_inv_trans_ref_time` (`reference_number`,`transaction_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_inventory_trans`
--

LOCK TABLES `wms_inventory_trans` WRITE;
/*!40000 ALTER TABLE `wms_inventory_trans` DISABLE KEYS */;
INSERT INTO `wms_inventory_trans` VALUES ('tr-001','admin','2025-11-10 09:20:00',NULL,NULL,NULL,'sku-01','A-01-02',NULL,120,'INBOUND','IN202511100001','入库确认上架：2025双十一备货采购入库','2025-11-10 09:20:00','B20251110',0),('tr-002','admin','2025-11-10 09:20:00',NULL,NULL,NULL,'sku-02','A-02-02',NULL,100,'INBOUND','IN202511100001','入库确认上架：2025双十一备货采购入库','2025-11-10 09:20:00','B20251110',0),('tr-003','admin','2026-03-18 10:10:00',NULL,NULL,NULL,'sku-07','C-01-01',NULL,80,'INBOUND','IN202603180001','入库确认上架：2026Q1工业轴承批量到货','2026-03-18 10:10:00','B20260318',0),('tr-004','admin','2026-03-18 10:10:00',NULL,NULL,NULL,'sku-08','C-01-02',NULL,60,'INBOUND','IN202603180001','入库确认上架：2026Q1工业轴承批量到货','2026-03-18 10:10:00','B20260318',0),('tr-005','admin','2026-08-20 13:40:00',NULL,NULL,NULL,'sku-03','A-03-01',NULL,200,'INBOUND','IN202608200001','入库确认上架：夏季饮用水旺季大宗入库','2026-08-20 13:40:00','B20260820',0),('tr-006','admin','2026-08-20 13:40:00',NULL,NULL,NULL,'sku-11','B-01-01',NULL,90,'INBOUND','IN202608200001','入库确认上架：夏季饮用水旺季大宗入库','2026-08-20 13:40:00','B20260618',0),('tr-007','admin','2026-12-05 09:50:00',NULL,NULL,NULL,'sku-05','D-01-03',NULL,100,'INBOUND','IN202612050001','入库确认上架：12月乳制品新鲜批次上架','2026-12-05 09:50:00','B20261120',0),('tr-008','admin','2026-12-05 09:50:00',NULL,NULL,NULL,'sku-06','D-02-02',NULL,80,'INBOUND','IN202612050001','入库确认上架：12月乳制品新鲜批次上架','2026-12-05 09:50:00','B20261025',0),('tr-009','admin','2026-12-19 14:00:00',NULL,NULL,NULL,'sku-01','A-01-02',NULL,-15,'OUTBOUND','OUT202612190001','发货交接出库（包裹 PKG202612190001 / 京东物流 JD202612190001）','2026-12-19 14:00:00','B20261101',0),('tr-010','admin','2026-12-19 15:30:00',NULL,NULL,NULL,'sku-07','C-01-01',NULL,-10,'OUTBOUND','OUT202612190002','发货交接出库（包裹 PKG202612190003 / 顺丰速运 SF162412190003）','2026-12-19 15:30:00','B20260510',0),('tr-011','admin','2026-12-19 17:40:00',NULL,NULL,NULL,'sku-05','D-01-03',NULL,-10,'OUTBOUND','OUT202612190003','发货交接出库（包裹 PKG202612190005 / 中通快运 ZTO202612190005）','2026-12-19 17:40:00','B20261120',0),('tr-012','admin','2025-11-19 15:30:00',NULL,NULL,NULL,'sku-01','A-01-02',NULL,-40,'OUTBOUND','OUT202511180001','发货交接出库（包裹 PKG202511190001 / 顺丰速运 SF162511190001）','2025-11-19 15:30:00','B20261101',0),('tr-013','admin','2025-11-19 15:30:00',NULL,NULL,NULL,'sku-03','A-03-01',NULL,-60,'OUTBOUND','OUT202511180001','发货交接出库（包裹 PKG202511190001 / 顺丰速运 SF162511190001）','2025-11-19 15:30:00','B20260820',0),('tr-014','admin','2026-02-16 14:20:00',NULL,NULL,NULL,'sku-07','C-01-01',NULL,-25,'OUTBOUND','OUT202602150001','发货交接出库（包裹 PKG202602160001 / 德邦快递 DPK202602160001）','2026-02-16 14:20:00','B20260510',0),('tr-015','admin','2026-02-16 14:20:00',NULL,NULL,NULL,'sku-08','C-01-02',NULL,-18,'OUTBOUND','OUT202602150001','发货交接出库（包裹 PKG202602160001 / 德邦快递 DPK202602160001）','2026-02-16 14:20:00','B20260622',0),('tr-016','admin','2026-06-11 16:45:00',NULL,NULL,NULL,'sku-11','B-01-01',NULL,-35,'OUTBOUND','OUT202606100001','发货交接出库（包裹 PKG202606110001 / 京东物流 JD202606110001）','2026-06-11 16:45:00','B20260618',0),('tr-017','admin','2026-06-11 16:45:00',NULL,NULL,NULL,'sku-02','A-02-02',NULL,-45,'OUTBOUND','OUT202606100001','发货交接出库（包裹 PKG202606110001 / 京东物流 JD202606110001）','2026-06-11 16:45:00','B20261010',0),('tr-018','admin','2026-12-16 17:10:00',NULL,NULL,NULL,'sku-05','D-01-03',NULL,-30,'OUTBOUND','OUT202612150001','发货交接出库（包裹 PKG202612160001 / 中通快运 ZTO202612160001）','2026-12-16 17:10:00','B20261120',0),('tr-019','admin','2026-12-16 17:10:00',NULL,NULL,NULL,'sku-06','D-02-02',NULL,-25,'OUTBOUND','OUT202612150001','发货交接出库（包裹 PKG202612160001 / 中通快运 ZTO202612160001）','2026-12-16 17:10:00','B20261025',0);
/*!40000 ALTER TABLE `wms_inventory_trans` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_out_orders`
--

DROP TABLE IF EXISTS `wms_out_orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_out_orders` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '出库单号',
  `order_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '出库类型',
  `order_source` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单来源',
  `order_source_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '来源单号',
  `warehouse_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '仓库id',
  `owner_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '货主id',
  `customer_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '客户id',
  `expected_ship_time` datetime DEFAULT NULL COMMENT '预计发货时间',
  `actual_ship_time` datetime DEFAULT NULL COMMENT '实际发货时间',
  `total_quantity` int DEFAULT NULL COMMENT '总商品数量',
  `total_sku` int DEFAULT NULL COMMENT '总sku种类数',
  `total_weight` int DEFAULT NULL COMMENT '总重量',
  `total_volume` int DEFAULT NULL COMMENT '总体积',
  `carrier_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '承运商编码',
  `consignee` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '收货人',
  `shipping_time` datetime DEFAULT NULL COMMENT '收货时间',
  `shipping_address` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '收货地址',
  `contact` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系方式',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '状态',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `wave_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '波次id',
  `created_waybill` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '0' COMMENT '是否创建运单',
  `shipment_strategy` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '包裹策略',
  `shipping_province` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '收件人省',
  `shipping_city` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '收件人市',
  `shipping_county` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '收件人县区',
  `region` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '省市区编码',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `index_status_createdwaybill` (`status`,`created_waybill`) USING BTREE,
  KEY `idx_out_orders_wh_status_time` (`warehouse_id`,`status`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='出库单主表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_out_orders`
--

LOCK TABLES `wms_out_orders` WRITE;
/*!40000 ALTER TABLE `wms_out_orders` DISABLE KEYS */;
INSERT INTO `wms_out_orders` VALUES ('out-01','admin','2026-12-24 09:10:00',NULL,NULL,NULL,'OUT202612240001','SALES','ERP','SO-20261224-101','wh-01','own-01',NULL,'2026-12-25 18:00:00',NULL,50,2,NULL,NULL,NULL,'王建国',NULL,'上海市浦东新区张江高科科苑路88号','13800138101','PENDING','华东KA商超红牛紧急补货（可测试FEFO优先分配临期批次）',NULL,'0',NULL,NULL,NULL,NULL,NULL,0),('out-02','admin','2026-12-24 09:45:00',NULL,NULL,NULL,'OUT202612240002','SALES','ERP','SO-20261224-102','wh-02','own-02',NULL,'2026-12-26 12:00:00',NULL,35,2,NULL,NULL,NULL,'刘志华',NULL,'东莞市松山湖高新区总部二路15号','13900139202','PENDING','自动化产线精密轴承采购出库',NULL,'0',NULL,NULL,NULL,NULL,NULL,0),('out-03','admin','2026-12-24 10:20:00',NULL,NULL,NULL,'OUT202612240003','TRANSFER','ERP','TO-20261224-005','wh-03','own-03',NULL,'2026-12-25 16:00:00',NULL,18,1,NULL,NULL,NULL,'张丽华',NULL,'天津市滨海新区泰达物流分拨中心','13600136303','PENDING','华北区域门店常温奶调拨（测试FEFO跳过已过期批次）',NULL,'0',NULL,NULL,NULL,NULL,NULL,0),('out-04','admin','2026-12-24 11:05:00',NULL,NULL,NULL,'OUT202612240004','SALES','ERP','SO-20261224-104','wh-01','own-04',NULL,'2026-12-26 18:00:00',NULL,12,1,NULL,NULL,NULL,'孙晓东',NULL,'苏州市工业园区星湖街328号','13700137404','PENDING','日化电商大促前置仓补货单',NULL,'0',NULL,NULL,NULL,NULL,NULL,0),('out-05','admin','2026-12-23 10:15:00',NULL,NULL,NULL,'OUT202612230001','SALES','ERP','SO-20261223-201','wh-01','own-01',NULL,'2026-12-25 12:00:00',NULL,35,2,NULL,NULL,NULL,'陈思远',NULL,'南京市江宁区将军大道55号','13811223301','ALLOCATED','已分配待组波-华东饮品订单1',NULL,'0',NULL,NULL,NULL,NULL,NULL,0),('out-06','admin','2026-12-23 11:20:00',NULL,NULL,NULL,'OUT202612230002','SALES','ERP','SO-20261223-202','wh-01','own-01',NULL,'2026-12-25 14:00:00',NULL,23,2,NULL,NULL,NULL,'吴明哲',NULL,'杭州市余杭区文一西路969号','13811223302','ALLOCATED','已分配待组波-华东饮品订单2（可与0001合并组波）',NULL,'0',NULL,NULL,NULL,NULL,NULL,0),('out-07','admin','2026-12-23 13:40:00',NULL,NULL,NULL,'OUT202612230003','SALES','ERP','SO-20261223-203','wh-02','own-02',NULL,'2026-12-25 18:00:00',NULL,22,2,NULL,NULL,NULL,'郑海涛',NULL,'广州市黄埔区科学大道112号','13922334403','ALLOCATED','已分配待组波-华南轴承急单',NULL,'0',NULL,NULL,NULL,NULL,NULL,0),('out-08','admin','2026-12-23 14:55:00',NULL,NULL,NULL,'OUT202612230004','SALES','ERP','SO-20261223-204','wh-03','own-03',NULL,'2026-12-25 17:00:00',NULL,15,1,NULL,NULL,NULL,'马俊杰',NULL,'北京市朝阳区望京SOHO塔2','13633445504','ALLOCATED','已分配待组波-华北乳品配送单',NULL,'0',NULL,NULL,NULL,NULL,NULL,0),('out-09','admin','2026-12-22 09:30:00',NULL,NULL,NULL,'OUT202612220001','SALES','ERP','SO-20261222-301','wh-01','own-01',NULL,'2026-12-24 18:00:00',NULL,50,2,NULL,NULL,NULL,'李明轩',NULL,'上海市闵行区虹桥商务区申长路','13855667701','ALLOCATED','已加入待拣货波次WAVE202612220001','wave-01','0',NULL,NULL,NULL,NULL,NULL,0),('out-10','admin','2026-12-22 11:10:00',NULL,NULL,NULL,'OUT202612220002','SALES','ERP','SO-20261222-302','wh-02','own-02',NULL,'2026-12-24 18:00:00',NULL,25,2,NULL,NULL,NULL,'许文强',NULL,'佛山市顺德区北滘工业大道18号','13966778802','ALLOCATED','已加入待拣货波次WAVE202612220002','wave-02','0',NULL,NULL,NULL,NULL,NULL,0),('out-11','admin','2026-12-22 14:00:00',NULL,NULL,NULL,'OUT202612220003','SALES','ERP','SO-20261222-303','wh-03','own-03',NULL,'2026-12-25 12:00:00',NULL,20,1,NULL,NULL,NULL,'韩雪梅',NULL,'石家庄市裕华区槐安东路136号','13677889903','ALLOCATED','已加入待拣货波次WAVE202612220003','wave-03','0',NULL,NULL,NULL,NULL,NULL,0),('out-12','admin','2026-12-21 09:20:00',NULL,NULL,NULL,'OUT202612210001','SALES','ERP','SO-20261221-401','wh-01','own-01',NULL,'2026-12-24 18:00:00',NULL,32,2,NULL,NULL,NULL,'沈佳妮',NULL,'无锡市滨湖区太湖大道1888号','13888990001','PICKED','拣货完成待打包-饮品订单','wave-04','0',NULL,NULL,NULL,NULL,NULL,0),('out-13','admin','2026-12-21 13:15:00',NULL,NULL,NULL,'OUT202612210002','SALES','ERP','SO-20261221-402','wh-02','own-02',NULL,'2026-12-24 18:00:00',NULL,15,1,NULL,NULL,NULL,'邓国强',NULL,'珠海市香洲区南屏科技园屏东二路','13999001102','PICKED','拣货完成待打包-精密轴承订单','wave-05','0',NULL,NULL,NULL,NULL,NULL,0),('out-14','admin','2026-12-21 15:30:00',NULL,NULL,NULL,'OUT202612210003','SALES','ERP','SO-20261221-403','wh-01','own-04',NULL,'2026-12-24 20:00:00',NULL,16,1,NULL,NULL,NULL,'方志敏',NULL,'宁波市鄞州区南部商务区天童南路','13711002203','PICKED','拣货完成待打包-日化洗护订单（已打包待交接1个包裹）','wave-06','0',NULL,NULL,NULL,NULL,NULL,0),('out-15','admin','2026-12-20 09:00:00',NULL,NULL,NULL,'OUT202612200001','SALES','ERP','SO-20261220-501','wh-01','own-01',NULL,'2026-12-23 18:00:00',NULL,20,1,NULL,NULL,NULL,'高明远',NULL,'合肥市蜀山区政务区潜山路','13822113301','SHORT_PICKED','货架外箱破损少拣2箱，按实拣18箱发货','wave-07','0',NULL,NULL,NULL,NULL,NULL,0),('out-16','admin','2026-12-20 11:30:00',NULL,NULL,NULL,'OUT202612200002','SALES','ERP','SO-20261220-502','wh-03','own-03',NULL,'2026-12-23 18:00:00',NULL,15,1,NULL,NULL,NULL,'梁慧敏',NULL,'济南市历下区经十路11111号','13633224402','SHORT_PICKED','临期批次抽检剔除3箱，实拣12箱','wave-08','0',NULL,NULL,NULL,NULL,NULL,0),('out-17','admin','2026-12-20 14:40:00',NULL,NULL,NULL,'OUT202612200003','SALES','ERP','SO-20261220-503','wh-02','own-02',NULL,'2026-12-24 12:00:00',NULL,10,1,NULL,NULL,NULL,'罗海峰',NULL,'中山市火炬开发区康乐大道22号','13944335503','SHORT_PICKED','螺栓盘点差异少拣1箱，已打包待交接','wave-09','0',NULL,NULL,NULL,NULL,NULL,0),('out-18','admin','2026-12-19 09:15:00',NULL,NULL,NULL,'OUT202612190001','SALES','ERP','SO-20261219-601','wh-01','own-01',NULL,'2026-12-22 18:00:00',NULL,30,1,NULL,NULL,NULL,'周志明',NULL,'上海市徐汇区漕河泾开发区桂平路','13855446601','PARTIAL_SHIPPED','一单两包：第1包15箱已发走，第2包15箱已打包待交接',NULL,'1',NULL,NULL,NULL,NULL,NULL,0),('out-19','admin','2026-12-19 11:40:00',NULL,NULL,NULL,'OUT202612190002','SALES','ERP','SO-20261219-602','wh-02','own-02',NULL,'2026-12-22 18:00:00',NULL,20,1,NULL,NULL,NULL,'林国栋',NULL,'深圳市南山区科技园科兴科学园','13966557702','PARTIAL_SHIPPED','一单两包：第1包10盒已发走，第2包10盒已打包待交接',NULL,'1',NULL,NULL,NULL,NULL,NULL,0),('out-20','admin','2026-12-19 14:20:00',NULL,NULL,NULL,'OUT202612190003','SALES','ERP','SO-20261219-603','wh-03','own-03',NULL,'2026-12-23 18:00:00',NULL,20,1,NULL,NULL,NULL,'陈建军',NULL,'北京市海淀区中关村软件园二期','13677668803','PARTIAL_SHIPPED','一单多包：首包10箱已发走，剩余10箱尚未打包（可测继续新建包裹）',NULL,'1',NULL,NULL,NULL,NULL,NULL,0),('out-21','admin','2025-11-18 10:00:00',NULL,NULL,NULL,'OUT202511180001','SALES','ERP','SO-20251118-801','wh-01','own-01',NULL,'2025-11-19 18:00:00','2025-11-19 15:30:00',100,2,NULL,NULL,NULL,'张伟',NULL,'上海市静安区南京西路1266号','13800011101','SHIPPED','2025年Q4饮品大促已完结订单',NULL,'1',NULL,NULL,NULL,NULL,NULL,0),('out-22','admin','2026-02-15 09:30:00',NULL,NULL,NULL,'OUT202602150001','SALES','ERP','SO-20260215-802','wh-02','own-02',NULL,'2026-02-16 18:00:00','2026-02-16 14:20:00',43,2,NULL,NULL,NULL,'李娜',NULL,'深圳市福田区车公庙泰然九路','13900022202','SHIPPED','2026年Q1节后复工轴承采购已发货',NULL,'1',NULL,NULL,NULL,NULL,NULL,0),('out-23','admin','2026-06-10 11:00:00',NULL,NULL,NULL,'OUT202606100001','SALES','ERP','SO-20260610-803','wh-01','own-04',NULL,'2026-06-11 18:00:00','2026-06-11 16:45:00',80,2,NULL,NULL,NULL,'王芳',NULL,'杭州市滨江区江南大道3888号','13700033303','SHIPPED','2026年618大促日化洗护已发货',NULL,'1',NULL,NULL,NULL,NULL,NULL,0),('out-24','admin','2026-12-15 14:10:00',NULL,NULL,NULL,'OUT202612150001','SALES','ERP','SO-20261215-804','wh-03','own-03',NULL,'2026-12-16 18:00:00','2026-12-16 17:10:00',55,2,NULL,NULL,NULL,'赵敏',NULL,'北京市丰台区丽泽商务区金唐大厦','13600044404','SHIPPED','2026年12月商超乳制品常规发货',NULL,'1',NULL,NULL,NULL,NULL,NULL,0),('out-25','admin','2026-12-10 10:15:00',NULL,NULL,NULL,'OUT202612100001','SALES','ERP','SO-20261210-901','wh-01','own-01',NULL,'2026-12-12 18:00:00',NULL,40,1,NULL,NULL,NULL,'钱进',NULL,'上海市杨浦区五角场万达广场','13899887701','CANCELLED','客户临时调整采购计划取消订单',NULL,'0',NULL,NULL,NULL,NULL,NULL,0),('out-26','admin','2026-12-11 15:20:00',NULL,NULL,NULL,'OUT202612110002','RETURN','ERP','RO-20261211-902','wh-02','own-02',NULL,'2026-12-13 18:00:00',NULL,10,1,NULL,NULL,NULL,'孙立新',NULL,'广州市天河区珠江新城花城大道','13988776602','CANCELLED','重复建单已作废取消',NULL,'0',NULL,NULL,NULL,NULL,NULL,0),('out-27','admin','2026-12-12 16:45:00',NULL,NULL,NULL,'OUT202612120003','TRANSFER','ERP','TO-20261212-903','wh-03','own-03',NULL,'2026-12-14 18:00:00',NULL,15,1,NULL,NULL,NULL,'周文涛',NULL,'廊坊市广阳区新华路88号','13677665503','CANCELLED','门店盘点暂缓调拨并已释放占位',NULL,'0',NULL,NULL,NULL,NULL,NULL,0);
/*!40000 ALTER TABLE `wms_out_orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_out_orders_allocation`
--

DROP TABLE IF EXISTS `wms_out_orders_allocation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_out_orders_allocation` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `order_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '出库单id',
  `order_item_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '出库单明细ID',
  `sku_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品id',
  `location_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '储位编号',
  `batch_number` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '批次号',
  `container_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '容器编号',
  `allocated_quantity` int NOT NULL COMMENT '分配数量',
  `picked_quantity` int DEFAULT NULL COMMENT '拣货数量',
  `inventory_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '库存id',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '状态',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='出库分配明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_out_orders_allocation`
--

LOCK TABLES `wms_out_orders_allocation` WRITE;
/*!40000 ALTER TABLE `wms_out_orders_allocation` DISABLE KEYS */;
INSERT INTO `wms_out_orders_allocation` VALUES ('al-001','admin','2026-12-23 10:15:00',NULL,NULL,NULL,'out-05','oi-007','sku-01','A-01-01','B20260715',NULL,10,0,'inv-01','ALLOCATED',0),('al-002','admin','2026-12-23 10:15:00',NULL,NULL,NULL,'out-05','oi-008','sku-03','A-03-01','B20260820',NULL,25,0,'inv-05','ALLOCATED',0),('al-003','admin','2026-12-23 11:20:00',NULL,NULL,NULL,'out-06','oi-009','sku-01','A-01-01','B20260715',NULL,8,0,'inv-01','ALLOCATED',0),('al-004','admin','2026-12-23 11:20:00',NULL,NULL,NULL,'out-06','oi-010','sku-02','A-02-02','B20261010',NULL,15,0,'inv-04','ALLOCATED',0),('al-005','admin','2026-12-23 13:40:00',NULL,NULL,NULL,'out-07','oi-011','sku-07','C-01-01','B20260510',NULL,12,0,'inv-09','ALLOCATED',0),('al-006','admin','2026-12-23 13:40:00',NULL,NULL,NULL,'out-07','oi-012','sku-08','C-01-02','B20260622',NULL,10,0,'inv-10','ALLOCATED',0),('al-007','admin','2026-12-23 14:55:00',NULL,NULL,NULL,'out-08','oi-013','sku-05','D-01-02','B20260712',NULL,15,0,'inv-14','ALLOCATED',0),('al-008','admin','2026-12-22 09:30:00',NULL,NULL,NULL,'out-09','oi-014','sku-02','A-02-02','B20261010',NULL,20,0,'inv-04','ALLOCATED',0),('al-009','admin','2026-12-22 09:30:00',NULL,NULL,NULL,'out-09','oi-015','sku-03','A-03-01','B20260820',NULL,30,0,'inv-05','ALLOCATED',0),('al-010','admin','2026-12-22 11:10:00',NULL,NULL,NULL,'out-10','oi-016','sku-07','C-01-01','B20260510',NULL,10,0,'inv-09','ALLOCATED',0),('al-011','admin','2026-12-22 11:10:00',NULL,NULL,NULL,'out-10','oi-017','sku-09','C-02-01','B20260730',NULL,15,0,'inv-11','ALLOCATED',0),('al-012','admin','2026-12-22 14:00:00',NULL,NULL,NULL,'out-11','oi-018','sku-06','D-02-02','B20261025',NULL,20,0,'inv-17','ALLOCATED',0),('al-013','admin','2026-12-21 09:20:00',NULL,NULL,NULL,'out-12','oi-019','sku-01','A-01-02','B20261101',NULL,12,12,'inv-02','PICKED',0),('al-014','admin','2026-12-21 09:20:00',NULL,NULL,NULL,'out-12','oi-020','sku-03','A-03-01','B20260820',NULL,20,20,'inv-05','PICKED',0),('al-015','admin','2026-12-21 13:15:00',NULL,NULL,NULL,'out-13','oi-021','sku-08','C-01-02','B20260622',NULL,15,15,'inv-10','PICKED',0),('al-016','admin','2026-12-21 15:30:00',NULL,NULL,NULL,'out-14','oi-022','sku-11','B-01-01','B20260618',NULL,16,16,'inv-07','PICKED',0),('al-017','admin','2026-12-20 09:00:00',NULL,NULL,NULL,'out-15','oi-023','sku-02','A-02-02','B20261010',NULL,20,18,'inv-04','SHORT_PICKED',0),('al-018','admin','2026-12-20 11:30:00',NULL,NULL,NULL,'out-16','oi-024','sku-05','D-01-03','B20261120',NULL,15,12,'inv-15','SHORT_PICKED',0),('al-019','admin','2026-12-20 14:40:00',NULL,NULL,NULL,'out-17','oi-025','sku-09','C-02-01','B20260730',NULL,10,9,'inv-11','SHORT_PICKED',0),('al-020','admin','2026-12-19 09:15:00',NULL,NULL,NULL,'out-18','oi-026','sku-01','A-01-02','B20261101',NULL,30,30,'inv-02','PARTIAL_SHIPPED',0),('al-021','admin','2026-12-19 11:40:00',NULL,NULL,NULL,'out-19','oi-027','sku-07','C-01-01','B20260510',NULL,20,20,'inv-09','PARTIAL_SHIPPED',0),('al-022','admin','2026-12-19 14:20:00',NULL,NULL,NULL,'out-20','oi-028','sku-05','D-01-03','B20261120',NULL,20,20,'inv-15','PARTIAL_SHIPPED',0),('al-023','admin','2025-11-18 10:00:00',NULL,NULL,NULL,'out-21','oi-029','sku-01','A-01-02','B20261101',NULL,40,40,'inv-02','SHIPPED',0),('al-024','admin','2025-11-18 10:00:00',NULL,NULL,NULL,'out-21','oi-030','sku-03','A-03-01','B20260820',NULL,60,60,'inv-05','SHIPPED',0),('al-025','admin','2026-02-15 09:30:00',NULL,NULL,NULL,'out-22','oi-031','sku-07','C-01-01','B20260510',NULL,25,25,'inv-09','SHIPPED',0),('al-026','admin','2026-02-15 09:30:00',NULL,NULL,NULL,'out-22','oi-032','sku-08','C-01-02','B20260622',NULL,18,18,'inv-10','SHIPPED',0),('al-027','admin','2026-06-10 11:00:00',NULL,NULL,NULL,'out-23','oi-033','sku-11','B-01-01','B20260618',NULL,35,35,'inv-07','SHIPPED',0),('al-028','admin','2026-06-10 11:00:00',NULL,NULL,NULL,'out-23','oi-034','sku-02','A-02-02','B20261010',NULL,45,45,'inv-04','SHIPPED',0),('al-029','admin','2026-12-15 14:10:00',NULL,NULL,NULL,'out-24','oi-035','sku-05','D-01-03','B20261120',NULL,30,30,'inv-15','SHIPPED',0),('al-030','admin','2026-12-15 14:10:00',NULL,NULL,NULL,'out-24','oi-036','sku-06','D-02-02','B20261025',NULL,25,25,'inv-17','SHIPPED',0);
/*!40000 ALTER TABLE `wms_out_orders_allocation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_out_orders_items`
--

DROP TABLE IF EXISTS `wms_out_orders_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_out_orders_items` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `order_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '出库单id',
  `sku_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品id',
  `expected_quantity` int NOT NULL DEFAULT '0' COMMENT '预期出库数量',
  `allocated_quantity` int DEFAULT '0' COMMENT '分配数量',
  `picked_quantity` int DEFAULT '0' COMMENT '拣货数量',
  `packed_quantity` int DEFAULT '0' COMMENT '打包数量',
  `unit_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '出库单价(元)',
  `amount` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '明细金额(元)',
  `batch_number` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '批次号',
  `expiry_date` date DEFAULT NULL COMMENT '保质期',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '状态',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='出库单明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_out_orders_items`
--

LOCK TABLES `wms_out_orders_items` WRITE;
/*!40000 ALTER TABLE `wms_out_orders_items` DISABLE KEYS */;
INSERT INTO `wms_out_orders_items` VALUES ('oi-001','admin','2026-12-24 09:10:00',NULL,NULL,NULL,'out-01','sku-01',20,0,0,0,148.00,2960.00,NULL,NULL,'PENDING',0),('oi-002','admin','2026-12-24 09:10:00',NULL,NULL,NULL,'out-01','sku-03',30,0,0,0,36.00,1080.00,NULL,NULL,'PENDING',0),('oi-003','admin','2026-12-24 09:45:00',NULL,NULL,NULL,'out-02','sku-07',15,0,0,0,215.00,3225.00,NULL,NULL,'PENDING',0),('oi-004','admin','2026-12-24 09:45:00',NULL,NULL,NULL,'out-02','sku-09',20,0,0,0,185.00,3700.00,NULL,NULL,'PENDING',0),('oi-005','admin','2026-12-24 10:20:00',NULL,NULL,NULL,'out-03','sku-05',18,0,0,0,72.00,1296.00,NULL,NULL,'PENDING',0),('oi-006','admin','2026-12-24 11:05:00',NULL,NULL,NULL,'out-04','sku-11',12,0,0,0,168.00,2016.00,NULL,NULL,'PENDING',0),('oi-007','admin','2026-12-23 10:15:00',NULL,NULL,NULL,'out-05','sku-01',10,10,0,0,148.00,1480.00,'B20260715','2027-01-10','ALLOCATED',0),('oi-008','admin','2026-12-23 10:15:00',NULL,NULL,NULL,'out-05','sku-03',25,25,0,0,36.00,900.00,'B20260820','2028-08-19','ALLOCATED',0),('oi-009','admin','2026-12-23 11:20:00',NULL,NULL,NULL,'out-06','sku-01',8,8,0,0,148.00,1184.00,'B20260715','2027-01-10','ALLOCATED',0),('oi-010','admin','2026-12-23 11:20:00',NULL,NULL,NULL,'out-06','sku-02',15,15,0,0,68.50,1027.50,'B20261010','2027-10-10','ALLOCATED',0),('oi-011','admin','2026-12-23 13:40:00',NULL,NULL,NULL,'out-07','sku-07',12,12,0,0,215.00,2580.00,'B20260510',NULL,'ALLOCATED',0),('oi-012','admin','2026-12-23 13:40:00',NULL,NULL,NULL,'out-07','sku-08',10,10,0,0,268.00,2680.00,'B20260622',NULL,'ALLOCATED',0),('oi-013','admin','2026-12-23 14:55:00',NULL,NULL,NULL,'out-08','sku-05',15,15,0,0,72.00,1080.00,'B20260712','2027-01-08','ALLOCATED',0),('oi-014','admin','2026-12-22 09:30:00',NULL,NULL,NULL,'out-09','sku-02',20,20,0,0,68.50,1370.00,'B20261010','2027-10-10','ALLOCATED',0),('oi-015','admin','2026-12-22 09:30:00',NULL,NULL,NULL,'out-09','sku-03',30,30,0,0,36.00,1080.00,'B20260820','2028-08-19','ALLOCATED',0),('oi-016','admin','2026-12-22 11:10:00',NULL,NULL,NULL,'out-10','sku-07',10,10,0,0,215.00,2150.00,'B20260510',NULL,'ALLOCATED',0),('oi-017','admin','2026-12-22 11:10:00',NULL,NULL,NULL,'out-10','sku-09',15,15,0,0,185.00,2775.00,'B20260730',NULL,'ALLOCATED',0),('oi-018','admin','2026-12-22 14:00:00',NULL,NULL,NULL,'out-11','sku-06',20,20,0,0,64.00,1280.00,'B20261025','2027-04-23','ALLOCATED',0),('oi-019','admin','2026-12-21 09:20:00',NULL,NULL,NULL,'out-12','sku-01',12,12,12,0,148.00,1776.00,'B20261101','2028-04-30','PICKED',0),('oi-020','admin','2026-12-21 09:20:00',NULL,NULL,NULL,'out-12','sku-03',20,20,20,0,36.00,720.00,'B20260820','2028-08-19','PICKED',0),('oi-021','admin','2026-12-21 13:15:00',NULL,NULL,NULL,'out-13','sku-08',15,15,15,0,268.00,4020.00,'B20260622',NULL,'PICKED',0),('oi-022','admin','2026-12-21 15:30:00',NULL,NULL,NULL,'out-14','sku-11',16,16,16,16,168.00,2688.00,'B20260618','2029-06-17','PICKED',0),('oi-023','admin','2026-12-20 09:00:00',NULL,NULL,NULL,'out-15','sku-02',20,20,18,0,68.50,1370.00,'B20261010','2027-10-10','SHORT_PICKED',0),('oi-024','admin','2026-12-20 11:30:00',NULL,NULL,NULL,'out-16','sku-05',15,15,12,0,72.00,1080.00,'B20261120','2027-05-19','SHORT_PICKED',0),('oi-025','admin','2026-12-20 14:40:00',NULL,NULL,NULL,'out-17','sku-09',10,10,9,9,185.00,1850.00,'B20260730',NULL,'SHORT_PICKED',0),('oi-026','admin','2026-12-19 09:15:00',NULL,NULL,NULL,'out-18','sku-01',30,30,30,30,148.00,4440.00,'B20261101','2028-04-30','PARTIAL_SHIPPED',0),('oi-027','admin','2026-12-19 11:40:00',NULL,NULL,NULL,'out-19','sku-07',20,20,20,20,215.00,4300.00,'B20260510',NULL,'PARTIAL_SHIPPED',0),('oi-028','admin','2026-12-19 14:20:00',NULL,NULL,NULL,'out-20','sku-05',20,20,20,10,72.00,1440.00,'B20261120','2027-05-19','PARTIAL_SHIPPED',0),('oi-029','admin','2025-11-18 10:00:00',NULL,NULL,NULL,'out-21','sku-01',40,40,40,40,148.00,5920.00,'B20261101','2028-04-30','SHIPPED',0),('oi-030','admin','2025-11-18 10:00:00',NULL,NULL,NULL,'out-21','sku-03',60,60,60,60,36.00,2160.00,'B20260820','2028-08-19','SHIPPED',0),('oi-031','admin','2026-02-15 09:30:00',NULL,NULL,NULL,'out-22','sku-07',25,25,25,25,215.00,5375.00,'B20260510',NULL,'SHIPPED',0),('oi-032','admin','2026-02-15 09:30:00',NULL,NULL,NULL,'out-22','sku-08',18,18,18,18,268.00,4824.00,'B20260622',NULL,'SHIPPED',0),('oi-033','admin','2026-06-10 11:00:00',NULL,NULL,NULL,'out-23','sku-11',35,35,35,35,168.00,5880.00,'B20260618','2029-06-17','SHIPPED',0),('oi-034','admin','2026-06-10 11:00:00',NULL,NULL,NULL,'out-23','sku-02',45,45,45,45,68.50,3082.50,'B20261010','2027-10-10','SHIPPED',0),('oi-035','admin','2026-12-15 14:10:00',NULL,NULL,NULL,'out-24','sku-05',30,30,30,30,72.00,2160.00,'B20261120','2027-05-19','SHIPPED',0),('oi-036','admin','2026-12-15 14:10:00',NULL,NULL,NULL,'out-24','sku-06',25,25,25,25,64.00,1600.00,'B20261025','2027-04-23','SHIPPED',0),('oi-037','admin','2026-12-10 10:15:00',NULL,NULL,NULL,'out-25','sku-03',40,0,0,0,36.00,1440.00,NULL,NULL,'CANCELLED',0),('oi-038','admin','2026-12-11 15:20:00',NULL,NULL,NULL,'out-26','sku-09',10,0,0,0,185.00,1850.00,NULL,NULL,'CANCELLED',0),('oi-039','admin','2026-12-12 16:45:00',NULL,NULL,NULL,'out-27','sku-06',15,0,0,0,64.00,960.00,NULL,NULL,'CANCELLED',0);
/*!40000 ALTER TABLE `wms_out_orders_items` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 */ /*!50003 TRIGGER `trg_out_item_auto_amount_ins` BEFORE INSERT ON `wms_out_orders_items` FOR EACH ROW BEGIN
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
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 */ /*!50003 TRIGGER `trg_out_item_auto_amount_upd` BEFORE UPDATE ON `wms_out_orders_items` FOR EACH ROW BEGIN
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
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `wms_product_categories`
--

DROP TABLE IF EXISTS `wms_product_categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_product_categories` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `category_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '类别名称',
  `parent_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '父节点',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '状态 ',
  `has_child` varchar(3) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '是否有子节点',
  `category_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '节点编码',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_product_categories`
--

LOCK TABLES `wms_product_categories` WRITE;
/*!40000 ALTER TABLE `wms_product_categories` DISABLE KEYS */;
INSERT INTO `wms_product_categories` VALUES ('cat-01','admin','2025-08-02 10:00:00',NULL,NULL,NULL,'功能饮品','0','1','0','CAT-DRINK',0),('cat-02','admin','2025-08-02 10:05:00',NULL,NULL,NULL,'瓶装饮用水','0','1','0','CAT-WATER',0),('cat-03','admin','2025-08-02 10:10:00',NULL,NULL,NULL,'常温乳制品','0','1','0','CAT-DAIRY',0),('cat-04','admin','2025-08-06 11:30:00',NULL,NULL,NULL,'工业轴承','0','1','0','CAT-BEAR',0),('cat-05','admin','2025-08-06 11:35:00',NULL,NULL,NULL,'精密紧固件','0','1','0','CAT-BOLT',0),('cat-06','admin','2025-10-08 10:15:00',NULL,NULL,NULL,'日用洗护','0','1','0','CAT-CARE',0);
/*!40000 ALTER TABLE `wms_product_categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_products`
--

DROP TABLE IF EXISTS `wms_products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_products` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品名称',
  `owner_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '货主id',
  `product_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品编码',
  `product_barcode` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品条码',
  `width` double(10,0) DEFAULT NULL COMMENT '宽',
  `length` double(10,0) DEFAULT NULL COMMENT '长',
  `height` double(10,0) DEFAULT NULL COMMENT '高',
  `volume` double(10,0) DEFAULT NULL COMMENT '体积',
  `gross_weight` double(10,0) DEFAULT NULL COMMENT '毛重',
  `net_weight` double(10,0) DEFAULT NULL COMMENT '净重',
  `category_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品一级分类id',
  `packaging_spec` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '包装规格',
  `maintenance_cycle` int DEFAULT NULL COMMENT '养护周期(天)',
  `shelf_life` int DEFAULT NULL COMMENT '保质期(天)',
  `unit` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '计量单位',
  `unit_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '参考单价(元)',
  `is_expiry_controlled` int DEFAULT NULL COMMENT '是否保质期管控',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '状态',
  `supplier_barcode` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '供应商条码',
  `product_batch` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品批次',
  `product_spec` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品规格',
  `product_brand` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品品牌',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `wms_products__uindex01` (`owner_id`,`product_code`) USING BTREE,
  UNIQUE KEY `wms_products_uindex02` (`product_barcode`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_products`
--

LOCK TABLES `wms_products` WRITE;
/*!40000 ALTER TABLE `wms_products` DISABLE KEYS */;
INSERT INTO `wms_products` VALUES ('sku-01','admin','2025-08-03 09:00:00',NULL,NULL,NULL,'红牛维生素功能饮料 250ml×24罐','own-01','DRK-RB-250','6920202888883',NULL,NULL,NULL,NULL,NULL,NULL,'cat-01',NULL,NULL,540,'箱',148.00,1,'1',NULL,NULL,'250ml×24罐/箱','红牛',0),('sku-02','admin','2025-08-03 09:10:00',NULL,NULL,NULL,'东鹏特饮能量饮料 500ml×15瓶','own-01','DRK-EP-500','6921168509256',NULL,NULL,NULL,NULL,NULL,NULL,'cat-01',NULL,NULL,365,'箱',68.50,1,'1',NULL,NULL,'500ml×15瓶/箱','东鹏',0),('sku-03','admin','2025-08-03 09:20:00',NULL,NULL,NULL,'农夫山泉饮用天然水 550ml×24瓶','own-01','WTR-NF-550','6921168509257',NULL,NULL,NULL,NULL,NULL,NULL,'cat-02',NULL,NULL,730,'箱',36.00,1,'1',NULL,NULL,'550ml×24瓶/箱','农夫山泉',0),('sku-04','admin','2025-08-03 09:30:00',NULL,NULL,NULL,'百岁山天然矿泉水 570ml×24瓶','own-01','WTR-BS-570','6922255451427',NULL,NULL,NULL,NULL,NULL,NULL,'cat-02',NULL,NULL,730,'箱',58.00,1,'1',NULL,NULL,'570ml×24瓶/箱','百岁山',0),('sku-05','admin','2025-09-16 09:00:00',NULL,NULL,NULL,'伊利金典纯牛奶 250ml×16盒','own-03','DRY-YL-250','6907992512570',NULL,NULL,NULL,NULL,NULL,NULL,'cat-03',NULL,NULL,180,'箱',72.00,1,'1',NULL,NULL,'250ml×16盒/箱','伊利',0),('sku-06','admin','2025-09-16 09:15:00',NULL,NULL,NULL,'蒙牛特仑苏纯牛奶 250ml×12盒','own-03','DRY-MN-250','6923644278114',NULL,NULL,NULL,NULL,NULL,NULL,'cat-03',NULL,NULL,180,'箱',64.00,1,'1',NULL,NULL,'250ml×12盒/箱','蒙牛',0),('sku-07','admin','2025-08-07 10:00:00',NULL,NULL,NULL,'SKF 6205-2RS 深沟球轴承','own-02','BRG-SKF-6205','7316577006205',NULL,NULL,NULL,NULL,NULL,NULL,'cat-04',NULL,NULL,NULL,'盒',215.00,0,'1',NULL,NULL,'25×52×15mm 10件/盒','SKF',0),('sku-08','admin','2025-08-07 10:15:00',NULL,NULL,NULL,'NSK 6306ZZ 高速精密轴承','own-02','BRG-NSK-6306','4547359006306',NULL,NULL,NULL,NULL,NULL,NULL,'cat-04',NULL,NULL,NULL,'盒',268.00,0,'1',NULL,NULL,'30×72×19mm 10件/盒','NSK',0),('sku-09','admin','2025-08-07 10:30:00',NULL,NULL,NULL,'304不锈钢外六角螺栓 M8×40','own-02','BLT-M8-304','6970012308040',NULL,NULL,NULL,NULL,NULL,NULL,'cat-05',NULL,NULL,NULL,'箱',185.00,0,'1',NULL,NULL,'500套/箱','东明',0),('sku-10','admin','2025-08-07 10:45:00',NULL,NULL,NULL,'10.9级高强度内六角螺钉 M12×60','own-02','BLT-M12-109','6970012312060',NULL,NULL,NULL,NULL,NULL,NULL,'cat-05',NULL,NULL,NULL,'箱',240.00,0,'1',NULL,NULL,'200套/箱','晋亿',0),('sku-11','admin','2025-10-09 09:00:00',NULL,NULL,NULL,'蓝月亮深层洁净洗衣液 3kg×4瓶','own-04','CAR-LY-3KG','6921555511024',NULL,NULL,NULL,NULL,NULL,NULL,'cat-06',NULL,NULL,1095,'箱',168.00,1,'1',NULL,NULL,'3kg×4瓶/箱','蓝月亮',0),('sku-12','admin','2025-10-09 09:20:00',NULL,NULL,NULL,'舒肤佳纯白清香沐浴露 1L×6瓶','own-04','CAR-SG-1KG','6903148274118',NULL,NULL,NULL,NULL,NULL,NULL,'cat-06',NULL,NULL,1095,'箱',192.00,1,'1',NULL,NULL,'1L×6瓶/箱','舒肤佳',0);
/*!40000 ALTER TABLE `wms_products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_shipment`
--

DROP TABLE IF EXISTS `wms_shipment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_shipment` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `shipment_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '包裹编码',
  `order_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '出库单id',
  `wave_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '波次id',
  `shipment_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '包裹类型',
  `carrier_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '承运商id',
  `tracking_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '物流单号',
  `packaging_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '包材id',
  `total_weight` double(10,0) DEFAULT NULL COMMENT '总重量',
  `weight_unit` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '重量单位',
  `size_length` double(10,0) DEFAULT NULL COMMENT '长',
  `size_width` double(10,0) DEFAULT NULL COMMENT '宽',
  `size_height` double(10,0) DEFAULT NULL COMMENT '高',
  `size_unit` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '尺寸单位',
  `total_volume` double(10,0) DEFAULT NULL COMMENT '总体积',
  `volume_unit` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '体积单位',
  `package_count` int DEFAULT NULL COMMENT '包裹件数',
  `from_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '送货地址',
  `to_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '收货地址',
  `contact` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系方式',
  `estimated_arrival` datetime DEFAULT NULL COMMENT '预计到达时间',
  `actual_departure` datetime DEFAULT NULL COMMENT '实际发货时间',
  `actual_arrival` datetime DEFAULT NULL COMMENT '实际到达时间',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '状态',
  `packer_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '打包人',
  `shipper_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发货人',
  `waybill_pdf` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '运单pdf',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_shipment`
--

LOCK TABLES `wms_shipment` WRITE;
/*!40000 ALTER TABLE `wms_shipment` DISABLE KEYS */;
INSERT INTO `wms_shipment` VALUES ('ship-01','admin','2026-12-21 17:10:00',NULL,NULL,NULL,'PKG202612210001','out-14','wave-06','EXPRESS','顺丰速运','SF162412210001',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'宁波市鄞州区南部商务区天童南路','13711002203',NULL,NULL,NULL,'PACKED','admin',NULL,NULL,0),('ship-02','admin','2026-12-20 16:30:00',NULL,NULL,NULL,'PKG202612200001','out-17','wave-09','EXPRESS','德邦快递','DPK202612200001',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'中山市火炬开发区康乐大道22号','13944335503',NULL,NULL,NULL,'PACKED','admin',NULL,NULL,0),('ship-03','admin','2026-12-19 15:20:00',NULL,NULL,NULL,'PKG202612190002','out-18',NULL,'EXPRESS','京东物流','JD202612190002',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'上海市徐汇区漕河泾开发区桂平路','13855446601',NULL,NULL,NULL,'PACKED','admin',NULL,NULL,0),('ship-04','admin','2026-12-19 16:10:00',NULL,NULL,NULL,'PKG202612190004','out-19',NULL,'EXPRESS','顺丰速运','SF162412190004',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'深圳市南山区科技园科兴科学园','13966557702',NULL,NULL,NULL,'PACKED','admin',NULL,NULL,0),('ship-05','admin','2026-12-19 10:30:00',NULL,NULL,NULL,'PKG202612190001','out-18',NULL,'EXPRESS','京东物流','JD202612190001',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'上海市徐汇区漕河泾开发区桂平路','13855446601',NULL,'2026-12-19 14:00:00',NULL,'SHIPPED','admin','admin',NULL,0),('ship-06','admin','2026-12-19 12:30:00',NULL,NULL,NULL,'PKG202612190003','out-19',NULL,'EXPRESS','顺丰速运','SF162412190003',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'深圳市南山区科技园科兴科学园','13966557702',NULL,'2026-12-19 15:30:00',NULL,'SHIPPED','admin','admin',NULL,0),('ship-07','admin','2026-12-19 15:10:00',NULL,NULL,NULL,'PKG202612190005','out-20',NULL,'EXPRESS','中通快运','ZTO202612190005',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'北京市海淀区中关村软件园二期','13677668803',NULL,'2026-12-19 17:40:00',NULL,'SHIPPED','admin','admin',NULL,0),('ship-08','admin','2025-11-19 11:00:00',NULL,NULL,NULL,'PKG202511190001','out-21',NULL,'EXPRESS','顺丰速运','SF162511190001',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'上海市静安区南京西路1266号','13800011101',NULL,'2025-11-19 15:30:00',NULL,'SHIPPED','admin','admin',NULL,0),('ship-09','admin','2026-02-16 10:30:00',NULL,NULL,NULL,'PKG202602160001','out-22',NULL,'EXPRESS','德邦快递','DPK202602160001',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'深圳市福田区车公庙泰然九路','13900022202',NULL,'2026-02-16 14:20:00',NULL,'SHIPPED','admin','admin',NULL,0),('ship-10','admin','2026-06-11 13:00:00',NULL,NULL,NULL,'PKG202606110001','out-23',NULL,'EXPRESS','京东物流','JD202606110001',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'杭州市滨江区江南大道3888号','13700033303',NULL,'2026-06-11 16:45:00',NULL,'SHIPPED','admin','admin',NULL,0),('ship-11','admin','2026-12-16 14:00:00',NULL,NULL,NULL,'PKG202612160001','out-24',NULL,'EXPRESS','中通快运','ZTO202612160001',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'北京市丰台区丽泽商务区金唐大厦','13600044404',NULL,'2026-12-16 17:10:00',NULL,'SHIPPED','admin','admin',NULL,0);
/*!40000 ALTER TABLE `wms_shipment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_shipment_detail`
--

DROP TABLE IF EXISTS `wms_shipment_detail`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_shipment_detail` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `shipment_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '包裹id',
  `order_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '出库单id',
  `order_item_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '出库单明细id',
  `sku_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品id',
  `quantity` int DEFAULT NULL COMMENT '数量',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_shipment_detail`
--

LOCK TABLES `wms_shipment_detail` WRITE;
/*!40000 ALTER TABLE `wms_shipment_detail` DISABLE KEYS */;
INSERT INTO `wms_shipment_detail` VALUES ('sd-001','admin','2026-12-21 17:10:00',NULL,NULL,NULL,'ship-01','out-14','oi-022','sku-11',16,0),('sd-002','admin','2026-12-20 16:30:00',NULL,NULL,NULL,'ship-02','out-17','oi-025','sku-09',9,0),('sd-003','admin','2026-12-19 15:20:00',NULL,NULL,NULL,'ship-03','out-18','oi-026','sku-01',15,0),('sd-004','admin','2026-12-19 16:10:00',NULL,NULL,NULL,'ship-04','out-19','oi-027','sku-07',10,0),('sd-005','admin','2026-12-19 10:30:00',NULL,NULL,NULL,'ship-05','out-18','oi-026','sku-01',15,0),('sd-006','admin','2026-12-19 12:30:00',NULL,NULL,NULL,'ship-06','out-19','oi-027','sku-07',10,0),('sd-007','admin','2026-12-19 15:10:00',NULL,NULL,NULL,'ship-07','out-20','oi-028','sku-05',10,0),('sd-008','admin','2025-11-19 11:00:00',NULL,NULL,NULL,'ship-08','out-21','oi-029','sku-01',40,0),('sd-009','admin','2025-11-19 11:00:00',NULL,NULL,NULL,'ship-08','out-21','oi-030','sku-03',60,0),('sd-010','admin','2026-02-16 10:30:00',NULL,NULL,NULL,'ship-09','out-22','oi-031','sku-07',25,0),('sd-011','admin','2026-02-16 10:30:00',NULL,NULL,NULL,'ship-09','out-22','oi-032','sku-08',18,0),('sd-012','admin','2026-06-11 13:00:00',NULL,NULL,NULL,'ship-10','out-23','oi-033','sku-11',35,0),('sd-013','admin','2026-06-11 13:00:00',NULL,NULL,NULL,'ship-10','out-23','oi-034','sku-02',45,0),('sd-014','admin','2026-12-16 14:00:00',NULL,NULL,NULL,'ship-11','out-24','oi-035','sku-05',30,0),('sd-015','admin','2026-12-16 14:00:00',NULL,NULL,NULL,'ship-11','out-24','oi-036','sku-06',25,0);
/*!40000 ALTER TABLE `wms_shipment_detail` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_stock_in_order_items`
--

DROP TABLE IF EXISTS `wms_stock_in_order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_stock_in_order_items` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `order_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '入库单id',
  `product_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品id',
  `expected_quantity` int DEFAULT '0' COMMENT '采购数量',
  `received_quantity` int DEFAULT '0' COMMENT '实际收货数量',
  `shelved_quantity` int DEFAULT '0' COMMENT '上架数量',
  `defective_quantity` int DEFAULT '0' COMMENT '不良品数量',
  `unit_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '入库单价(元)',
  `amount` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '明细金额(元)',
  `remarks` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '状态',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `wms_stock_in_inorder_uindex` (`order_id`,`product_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_stock_in_order_items`
--

LOCK TABLES `wms_stock_in_order_items` WRITE;
/*!40000 ALTER TABLE `wms_stock_in_order_items` DISABLE KEYS */;
INSERT INTO `wms_stock_in_order_items` VALUES ('ini-001','admin','2026-12-24 09:15:00',NULL,NULL,NULL,'in-01','sku-01',60,0,0,0,148.00,8880.00,NULL,'PENDING',0),('ini-002','admin','2026-12-24 09:15:00',NULL,NULL,NULL,'in-01','sku-03',80,0,0,0,36.00,2880.00,NULL,'PENDING',0),('ini-003','admin','2026-12-24 10:30:00',NULL,NULL,NULL,'in-02','sku-09',40,0,0,0,185.00,7400.00,NULL,'PENDING',0),('ini-004','admin','2026-12-24 10:30:00',NULL,NULL,NULL,'in-02','sku-10',50,0,0,0,240.00,12000.00,NULL,'PENDING',0),('ini-005','admin','2026-12-23 15:20:00',NULL,NULL,NULL,'in-03','sku-05',50,0,0,0,72.00,3600.00,NULL,'PENDING',0),('ini-006','admin','2026-12-23 15:20:00',NULL,NULL,NULL,'in-03','sku-06',40,0,0,0,64.00,2560.00,NULL,'PENDING',0),('ini-007','admin','2026-12-23 16:45:00',NULL,NULL,NULL,'in-04','sku-11',20,0,0,0,168.00,3360.00,NULL,'PENDING',0),('ini-008','admin','2026-12-23 16:45:00',NULL,NULL,NULL,'in-04','sku-12',15,0,0,0,192.00,2880.00,NULL,'PENDING',0),('ini-009','admin','2025-11-10 09:20:00',NULL,NULL,NULL,'in-05','sku-01',120,120,120,0,148.00,17760.00,NULL,'COMPLETED',0),('ini-010','admin','2025-11-10 09:20:00',NULL,NULL,NULL,'in-05','sku-02',100,100,100,0,68.50,6850.00,NULL,'COMPLETED',0),('ini-011','admin','2026-03-18 10:10:00',NULL,NULL,NULL,'in-06','sku-07',80,80,80,0,215.00,17200.00,NULL,'COMPLETED',0),('ini-012','admin','2026-03-18 10:10:00',NULL,NULL,NULL,'in-06','sku-08',60,60,60,0,268.00,16080.00,NULL,'COMPLETED',0),('ini-013','admin','2026-08-20 13:40:00',NULL,NULL,NULL,'in-07','sku-03',200,200,200,0,36.00,7200.00,NULL,'COMPLETED',0),('ini-014','admin','2026-08-20 13:40:00',NULL,NULL,NULL,'in-07','sku-11',90,90,90,0,168.00,15120.00,NULL,'COMPLETED',0),('ini-015','admin','2026-12-05 09:50:00',NULL,NULL,NULL,'in-08','sku-05',100,100,100,0,72.00,7200.00,NULL,'COMPLETED',0),('ini-016','admin','2026-12-05 09:50:00',NULL,NULL,NULL,'in-08','sku-06',80,80,80,0,64.00,5120.00,NULL,'COMPLETED',0);
/*!40000 ALTER TABLE `wms_stock_in_order_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_stock_in_orders`
--

DROP TABLE IF EXISTS `wms_stock_in_orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_stock_in_orders` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `order_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '入库单号',
  `order_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '入库类型',
  `source_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '来源单号',
  `owner_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '货主id',
  `expected_arrival_time` datetime DEFAULT NULL COMMENT '预计到货时间',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '状态',
  `remarks` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `total_expected_quantity` int DEFAULT NULL COMMENT '预期总数量(冗余字段)',
  `total_received_quantity` int DEFAULT NULL COMMENT '实际收货总量',
  `total_shelved_quantity` int DEFAULT NULL COMMENT '已上架总量',
  `total_defective_quantity` int DEFAULT NULL COMMENT '不良品总数量(冗余字段)',
  `warehouse_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '仓库',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_stock_in_wh_time` (`warehouse_id`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_stock_in_orders`
--

LOCK TABLES `wms_stock_in_orders` WRITE;
/*!40000 ALTER TABLE `wms_stock_in_orders` DISABLE KEYS */;
INSERT INTO `wms_stock_in_orders` VALUES ('in-01','admin','2026-12-24 09:15:00',NULL,NULL,NULL,'IN202612240001','PURCHASE','PO-20261224-01','own-01','2026-12-25 14:00:00','PENDING','华东仓红牛与矿泉水常规补货',140,0,0,0,'wh-01',0),('in-02','admin','2026-12-24 10:30:00',NULL,NULL,NULL,'IN202612240002','PURCHASE','PO-20261224-02','own-02','2026-12-26 10:00:00','PENDING','华南仓高强度螺栓紧固件补货',90,0,0,0,'wh-02',0),('in-03','admin','2026-12-23 15:20:00',NULL,NULL,NULL,'IN202612230003','TRANSFER','TR-20261223-08','own-03','2026-12-25 09:00:00','PENDING','华北仓年末乳制品备货调拨',90,0,0,0,'wh-03',0),('in-04','admin','2026-12-23 16:45:00',NULL,NULL,NULL,'IN202612230004','RETURN','RT-20261223-02','own-04','2026-12-25 11:00:00','PENDING','商超退回未拆封洗衣液入库',35,0,0,0,'wh-01',0),('in-05','admin','2025-11-10 09:20:00',NULL,NULL,NULL,'IN202511100001','PURCHASE','PO-20251110-11','own-01','2025-11-10 16:00:00','COMPLETED','2025双十一备货采购入库',220,220,220,0,'wh-01',0),('in-06','admin','2026-03-18 10:10:00',NULL,NULL,NULL,'IN202603180001','PURCHASE','PO-20260318-05','own-02','2026-03-18 15:00:00','COMPLETED','2026Q1工业轴承批量到货',140,140,140,0,'wh-02',0),('in-07','admin','2026-08-20 13:40:00',NULL,NULL,NULL,'IN202608200001','PURCHASE','PO-20260820-09','own-01','2026-08-20 17:00:00','COMPLETED','夏季饮用水旺季大宗入库',290,290,290,0,'wh-01',0),('in-08','admin','2026-12-05 09:50:00',NULL,NULL,NULL,'IN202612050001','PURCHASE','PO-20261205-03','own-03','2026-12-05 14:30:00','COMPLETED','12月乳制品新鲜批次上架',180,180,180,0,'wh-03',0);
/*!40000 ALTER TABLE `wms_stock_in_orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_sys_user`
--

DROP TABLE IF EXISTS `wms_sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_sys_user` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '登录账号',
  `password_hash` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码哈希(SHA-256加盐)',
  `salt` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '加密盐值',
  `display_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '显示名称',
  `role` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色(ADMIN/OPERATOR)',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '1' COMMENT '状态(1启用/0停用)',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'system' COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'system' COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新日期',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_wms_sys_user_username` (`username`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='系统登录用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_sys_user`
--

LOCK TABLES `wms_sys_user` WRITE;
/*!40000 ALTER TABLE `wms_sys_user` DISABLE KEYS */;
INSERT INTO `wms_sys_user` VALUES ('u-admin-001','admin','f3a9d5ba10906d6f65627170c1caaac8aa29b4e55027863ce40927bb5413744d','nova_wms_admin_2026','系统管理员','ADMIN','1','2026-12-24 16:54:37','system','2026-12-10 16:26:45','admin','2026-12-24 16:54:37'),('u-operator-001','operator','7b5af5d0f472e5d60cecec1f6ccb68a5a4f6617d281b8a7fec9cd37c4b8c7789','nova_wms_op_2026','库管员','OPERATOR','1','2026-12-23 16:31:48','system','2026-12-10 16:26:45','operator','2026-12-23 16:31:48');
/*!40000 ALTER TABLE `wms_sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_warehouses`
--

DROP TABLE IF EXISTS `wms_warehouses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_warehouses` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `warehouse_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '仓库代码',
  `warehouse_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '仓库名称',
  `warehouse_attr` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '仓库属性',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '状态: 创建,启动,禁用',
  `tenant_id` int DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_warehouses`
--

LOCK TABLES `wms_warehouses` WRITE;
/*!40000 ALTER TABLE `wms_warehouses` DISABLE KEYS */;
INSERT INTO `wms_warehouses` VALUES ('wh-01','admin','2025-08-01 09:00:00',NULL,NULL,NULL,'WH-HD-01','华东成品中心仓','FINISHED_GOODS','ACTIVE',0),('wh-02','admin','2025-08-05 10:30:00',NULL,NULL,NULL,'WH-HN-02','华南原料备件仓','RAW_MATERIAL','ACTIVE',0),('wh-03','admin','2025-09-12 14:15:00',NULL,NULL,NULL,'WH-HB-03','华北区域配送仓','FINISHED_GOODS','ACTIVE',0),('wh-04','admin','2025-10-20 16:00:00',NULL,NULL,NULL,'WH-XN-04','西南备用冷链仓','FINISHED_GOODS','INACTIVE',0);
/*!40000 ALTER TABLE `wms_warehouses` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_wave_master`
--

DROP TABLE IF EXISTS `wms_wave_master`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_wave_master` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `wave_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '波次编号',
  `warehouse_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '仓库id',
  `zone_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '储区id',
  `wave_rule_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '波次策略',
  `total_orders` int NOT NULL COMMENT '订单数量',
  `total_items` int NOT NULL COMMENT 'sku种类数量',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '状态',
  `remark` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `total_skus` int NOT NULL COMMENT 'sku数量',
  `picked_quantity` int DEFAULT '0' COMMENT '拣货数量',
  `sorting_quantity` int DEFAULT '0' COMMENT '分拣数量',
  `sorting_order_quantity` int DEFAULT '0' COMMENT '分拣订单数',
  `tenant_id` int DEFAULT '0',
  `pick_path` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  `pick_path_img` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_wave_master`
--

LOCK TABLES `wms_wave_master` WRITE;
/*!40000 ALTER TABLE `wms_wave_master` DISABLE KEYS */;
INSERT INTO `wms_wave_master` VALUES ('wave-01','admin','2026-12-22 10:00:00',NULL,NULL,NULL,'WAVE202612220001','wh-01',NULL,'MANUAL',1,50,'PENDING','华东饮品早班拣货波次',2,0,0,0,0,NULL,NULL),('wave-02','admin','2026-12-22 11:40:00',NULL,NULL,NULL,'WAVE202612220002','wh-02',NULL,'MANUAL',1,25,'PENDING','华南机电备件午间波次',2,0,0,0,0,NULL,NULL),('wave-03','admin','2026-12-22 14:25:00',NULL,NULL,NULL,'WAVE202612220003','wh-03',NULL,'MANUAL',1,20,'PENDING','华北乳品常规拣货波次',1,0,0,0,0,NULL,NULL),('wave-04','admin','2026-12-21 10:00:00',NULL,NULL,NULL,'WAVE202612210001','wh-01',NULL,'MANUAL',1,32,'PICKED','华东饮品全拣完成',2,32,0,0,0,NULL,NULL),('wave-05','admin','2026-12-21 14:00:00',NULL,NULL,NULL,'WAVE202612210002','wh-02',NULL,'MANUAL',1,15,'PICKED','华南轴承拣货完成',1,15,0,0,0,NULL,NULL),('wave-06','admin','2026-12-21 16:00:00',NULL,NULL,NULL,'WAVE202612210003','wh-01',NULL,'MANUAL',1,16,'PICKED','华东日化拣货完成',1,16,0,0,0,NULL,NULL),('wave-07','admin','2026-12-20 09:40:00',NULL,NULL,NULL,'WAVE202612200001','wh-01',NULL,'MANUAL',1,20,'SHORT_PICKED','外箱受潮破损短拣2箱',1,18,0,0,0,NULL,NULL),('wave-08','admin','2026-12-20 12:05:00',NULL,NULL,NULL,'WAVE202612200002','wh-03',NULL,'MANUAL',1,15,'SHORT_PICKED','抽检剔除破包短拣3箱',1,12,0,0,0,NULL,NULL),('wave-09','admin','2026-12-20 15:10:00',NULL,NULL,NULL,'WAVE202612200003','wh-02',NULL,'MANUAL',1,10,'SHORT_PICKED','盘点差异短拣1箱',1,9,0,0,0,NULL,NULL);
/*!40000 ALTER TABLE `wms_wave_master` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wms_wave_sku_summary`
--

DROP TABLE IF EXISTS `wms_wave_sku_summary`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wms_wave_sku_summary` (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属部门',
  `wave_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '波次id',
  `sku_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商品id',
  `owner_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '货主id',
  `product_barcode` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商品条码',
  `location_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '储位编码',
  `batch_number` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '批次号',
  `container_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '容器编码',
  `allocated_quantity` int NOT NULL COMMENT '分配数量',
  `picked_quantity` int NOT NULL DEFAULT '0' COMMENT '拣货数量',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '状态',
  `tenant_id` int DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `wms_wave_sku_summary__unique1` (`owner_id`,`sku_id`,`batch_number`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wms_wave_sku_summary`
--

LOCK TABLES `wms_wave_sku_summary` WRITE;
/*!40000 ALTER TABLE `wms_wave_sku_summary` DISABLE KEYS */;
INSERT INTO `wms_wave_sku_summary` VALUES ('ws-001','admin','2026-12-22 10:00:00',NULL,NULL,NULL,'wave-01','sku-02','own-01','6921168509256','A-02-02','B20261010',NULL,20,0,'PENDING',0),('ws-002','admin','2026-12-22 10:00:00',NULL,NULL,NULL,'wave-01','sku-03','own-01','6921168509257','A-03-01','B20260820',NULL,30,0,'PENDING',0),('ws-003','admin','2026-12-22 11:40:00',NULL,NULL,NULL,'wave-02','sku-07','own-02','7316577006205','C-01-01','B20260510',NULL,10,0,'PENDING',0),('ws-004','admin','2026-12-22 11:40:00',NULL,NULL,NULL,'wave-02','sku-09','own-02','6970012308040','C-02-01','B20260730',NULL,15,0,'PENDING',0),('ws-005','admin','2026-12-22 14:25:00',NULL,NULL,NULL,'wave-03','sku-06','own-03','6923644278114','D-02-02','B20261025',NULL,20,0,'PENDING',0),('ws-006','admin','2026-12-21 10:00:00',NULL,NULL,NULL,'wave-04','sku-01','own-01','6920202888883','A-01-02','B20261101',NULL,12,12,'PICKED',0),('ws-007','admin','2026-12-21 10:00:00',NULL,NULL,NULL,'wave-04','sku-03','own-01','6921168509257','A-03-01','B20260820',NULL,20,20,'PICKED',0),('ws-008','admin','2026-12-21 14:00:00',NULL,NULL,NULL,'wave-05','sku-08','own-02','4547359006306','C-01-02','B20260622',NULL,15,15,'PICKED',0),('ws-009','admin','2026-12-21 16:00:00',NULL,NULL,NULL,'wave-06','sku-11','own-04','6921555511024','B-01-01','B20260618',NULL,16,16,'PICKED',0),('ws-010','admin','2026-12-20 09:40:00',NULL,NULL,NULL,'wave-07','sku-02','own-01','6921168509256','A-02-02','B20261010',NULL,20,18,'SHORT_PICKED',0),('ws-011','admin','2026-12-20 12:05:00',NULL,NULL,NULL,'wave-08','sku-05','own-03','6907992512570','D-01-03','B20261120',NULL,15,12,'SHORT_PICKED',0),('ws-012','admin','2026-12-20 15:10:00',NULL,NULL,NULL,'wave-09','sku-09','own-02','6970012308040','C-02-01','B20260730',NULL,10,9,'SHORT_PICKED',0);
/*!40000 ALTER TABLE `wms_wave_sku_summary` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'study_mysql'
--
/*!50003 DROP FUNCTION IF EXISTS `fn_get_available_stock` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE FUNCTION `fn_get_available_stock`(
    p_warehouse_id VARCHAR(32),
    p_owner_id VARCHAR(32),
    p_product_id VARCHAR(32)
) RETURNS int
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
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP FUNCTION IF EXISTS `fn_inventory_warning_tag` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE FUNCTION `fn_inventory_warning_tag`(
    p_available_qty INT,
    p_expiry_date DATE
) RETURNS varchar(20) CHARSET utf8mb4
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
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_outbound_summary` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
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
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Final view structure for view `v_inbound_detail`
--

/*!50001 DROP VIEW IF EXISTS `v_inbound_detail`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 SQL SECURITY DEFINER */
/*!50001 VIEW `v_inbound_detail` AS select `ii`.`id` AS `item_id`,`o`.`id` AS `order_id`,`o`.`order_number` AS `order_number`,`o`.`order_type` AS `order_type`,`o`.`status` AS `order_status`,`o`.`warehouse_id` AS `warehouse_id`,`w`.`warehouse_name` AS `warehouse_name`,`o`.`owner_id` AS `owner_id`,`co`.`owner_name` AS `owner_name`,`ii`.`product_id` AS `product_id`,`p`.`product_code` AS `product_code`,`p`.`product_name` AS `product_name`,`p`.`category_id` AS `category_id`,coalesce(`c`.`category_code`,'') AS `category_code`,coalesce(`c`.`category_name`,'未分类') AS `category_name`,`ii`.`expected_quantity` AS `expected_quantity`,coalesce(`ii`.`received_quantity`,0) AS `received_quantity`,`ii`.`unit_price` AS `unit_price`,`ii`.`amount` AS `amount`,`o`.`create_time` AS `biz_time`,date_format(`o`.`create_time`,'%Y') AS `stat_year`,concat(year(`o`.`create_time`),'-Q',quarter(`o`.`create_time`)) AS `stat_quarter`,date_format(`o`.`create_time`,'%Y-%m') AS `stat_month` from (((((`wms_stock_in_order_items` `ii` join `wms_stock_in_orders` `o` on((`ii`.`order_id` = `o`.`id`))) left join `wms_products` `p` on((`ii`.`product_id` = `p`.`id`))) left join `wms_product_categories` `c` on((`p`.`category_id` = `c`.`id`))) left join `wms_warehouses` `w` on((`o`.`warehouse_id` = `w`.`id`))) left join `wms_cargo_owners` `co` on((`o`.`owner_id` = `co`.`id`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_inventory_overview`
--

/*!50001 DROP VIEW IF EXISTS `v_inventory_overview`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 SQL SECURITY DEFINER */
/*!50001 VIEW `v_inventory_overview` AS select `i`.`id` AS `inventory_id`,`i`.`warehouse_id` AS `warehouse_id`,`w`.`warehouse_code` AS `warehouse_code`,`w`.`warehouse_name` AS `warehouse_name`,`i`.`owner_id` AS `owner_id`,`o`.`owner_code` AS `owner_code`,`o`.`owner_name` AS `owner_name`,`i`.`product_id` AS `product_id`,`p`.`product_code` AS `product_code`,`p`.`product_name` AS `product_name`,`p`.`product_barcode` AS `product_barcode`,`p`.`product_spec` AS `product_spec`,`p`.`unit` AS `unit`,`p`.`unit_price` AS `unit_price`,`p`.`category_id` AS `category_id`,`c`.`category_code` AS `category_code`,`c`.`category_name` AS `category_name`,`i`.`location_code` AS `location_code`,`i`.`container_code` AS `container_code`,`i`.`batch_number` AS `batch_number`,`i`.`stock_quantity` AS `stock_quantity`,coalesce(`i`.`allocated_quantity`,0) AS `allocated_quantity`,coalesce(`i`.`available_quantity`,0) AS `available_quantity`,round((`i`.`stock_quantity` * coalesce(`p`.`unit_price`,0)),2) AS `stock_amount`,`i`.`is_sellable` AS `is_sellable`,`i`.`stock_in_time` AS `stock_in_time`,`i`.`expiry_date` AS `expiry_date`,`fn_inventory_warning_tag`(`i`.`available_quantity`,`i`.`expiry_date`) AS `warning_tag` from ((((`wms_inventory` `i` left join `wms_products` `p` on((`i`.`product_id` = `p`.`id`))) left join `wms_product_categories` `c` on((`p`.`category_id` = `c`.`id`))) left join `wms_warehouses` `w` on((`i`.`warehouse_id` = `w`.`id`))) left join `wms_cargo_owners` `o` on((`i`.`owner_id` = `o`.`id`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_outbound_detail`
--

/*!50001 DROP VIEW IF EXISTS `v_outbound_detail`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 SQL SECURITY DEFINER */
/*!50001 VIEW `v_outbound_detail` AS select `oi`.`id` AS `item_id`,`o`.`id` AS `order_id`,`o`.`order_no` AS `order_no`,`o`.`order_type` AS `order_type`,`o`.`status` AS `order_status`,`o`.`warehouse_id` AS `warehouse_id`,`w`.`warehouse_name` AS `warehouse_name`,`o`.`owner_id` AS `owner_id`,`co`.`owner_name` AS `owner_name`,`oi`.`sku_id` AS `product_id`,`p`.`product_code` AS `product_code`,`p`.`product_name` AS `product_name`,`p`.`category_id` AS `category_id`,coalesce(`c`.`category_code`,'') AS `category_code`,coalesce(`c`.`category_name`,'未分类') AS `category_name`,`oi`.`expected_quantity` AS `expected_quantity`,coalesce(`oi`.`allocated_quantity`,0) AS `allocated_quantity`,coalesce(`oi`.`picked_quantity`,0) AS `picked_quantity`,coalesce(`oi`.`packed_quantity`,0) AS `packed_quantity`,`oi`.`unit_price` AS `unit_price`,`oi`.`amount` AS `amount`,coalesce(`o`.`actual_ship_time`,`o`.`create_time`) AS `biz_time`,date_format(coalesce(`o`.`actual_ship_time`,`o`.`create_time`),'%Y') AS `stat_year`,concat(year(coalesce(`o`.`actual_ship_time`,`o`.`create_time`)),'-Q',quarter(coalesce(`o`.`actual_ship_time`,`o`.`create_time`))) AS `stat_quarter`,date_format(coalesce(`o`.`actual_ship_time`,`o`.`create_time`),'%Y-%m') AS `stat_month` from (((((`wms_out_orders_items` `oi` join `wms_out_orders` `o` on((`oi`.`order_id` = `o`.`id`))) left join `wms_products` `p` on((`oi`.`sku_id` = `p`.`id`))) left join `wms_product_categories` `c` on((`p`.`category_id` = `c`.`id`))) left join `wms_warehouses` `w` on((`o`.`warehouse_id` = `w`.`id`))) left join `wms_cargo_owners` `co` on((`o`.`owner_id` = `co`.`id`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-24  9:53:29
