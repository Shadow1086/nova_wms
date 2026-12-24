# 星辰 WMS 仓库管理系统（数据库课设）

本项目为基于星辰 WMS 裁剪与扩展的课程设计仓库管理系统，**以出库业务为核心重点**，同时以轻量方式补齐课程设计要求的物资分类、多仓库、入库、多维统计、单据打印及安全备份能力，避免过度复杂化。

## 1. 工作区结构与指针

| 目录 / 文件 | 用途 | 备注 / 坑点 |
| --- | --- | --- |
| `nova_wms_backend/` | 后端工程（Spring Boot 4.0.7 + Java 21 + MyBatis-Plus 3.5.17 + Druid + Hutool） | 多模块：`nova-wms-common`（包 `com.ck.it`）、`nova-wms-pojo`、`nova-wms-server`（包 `com.ck.nova.nova_wms`）。旧 `nova_wms_backend/AGENTS.md` 中仍残留 `navo_wms` 旧名，以实际代码路径为准。 |
| `navo_wms_fortend/` | 前端工程（Vue 3.5 + Vite 6 + TypeScript + Element Plus + Axios） | 默认开启 Mock（`VITE_OUTBOUND_USE_MOCK=true`），详细约定见 `navo_wms_fortend/AGENTS.md`。 |
| `docs/星辰WMS仓储业务需求.md` | 出库核心业务规则与验收场景 | 定义 FEFO、分配占位、发货实扣、波次、一单多包、短拣与流水追溯口径；涉及出库流转时先读此文档。 |
| `docs/sql/` | 数据库建表与初始化 SQL | `wms_tablea_create.sql` + `wms_10_tables_data.sql`（原始 10 表）；`wms_extra_5_tables.sql`（从 `sky-wms-mysql` 补入的 5 表）；`wms_add_price_columns.sql`（补充单价与金额字段）；`wms_db_objects.sql`（2 函数、3 视图、3 触发器、1 存储过程、4 联合索引）；`wms_add_sys_user.sql`（新增登录用户表 `wms_sys_user`）；`nova_wms_full.sql`（整合单文件全量脚本）。 |

### 关键实现现状与坑点

- **后端进度**：仅完成原 10 张表的 Entity / Mapper / Service 骨架与 1 个接口 `GET /api/cargo-owners`（`CargoOwnersController`）；新补入的 5 张表尚无 Entity / Mapper / Service。
- **Mapper XML 路径不一致**：自动生成的 XML 位于 `nova-wms-server/src/main/resources/generator/mapper/`，而 `application.yaml` 配置的 `mybatis-plus.mapper-locations` 为 `classpath*:/mapper/**/*.xml`。编写自定义 SQL 时将 XML 放到 `resources/mapper/` 下，或显式调整扫描路径。
- **前端进度**：仅 `/outbound` 有 Mock 演示页，其余路由均为 `PlaceholderPage.vue`，尚未新增仓库管理、物资类别、入库管理、统计报表与备份恢复页面。

## 2. 数据库环境与 16 张表

- **开发库**：Docker 容器 `study_mysql`（MySQL 8.4.9），端口 `127.0.0.1:13310`，库名 `study_mysql`。
- **连接配置**：`nova_wms_backend/nova-wms-server/src/main/resources/application-dev.yaml`（服务端口 `8084`，密码读 `DB_PASSWORD` 或 `nova_wms_backend/.env` 中的 `DATABASE-PASSWORD`）。
- **源库参考**：Docker 容器 `sky-wms-mysql`（库 `sky_wms`）包含原完整项目表，按需提取，不盲目全量引入。

| 分组 | 表名 | 来源 | 核心用途 |
| --- | --- | --- | --- |
| **出库核心（重点）** | `wms_out_orders`、`wms_out_orders_items`、`wms_out_orders_allocation` | 原 10 表 | 出库单主表、明细、库存分配明细 |
| **出库核心（重点）** | `wms_wave_master`、`wms_wave_sku_summary` | 原 10 表 | 波次主表、波次 SKU 拣货汇总 |
| **出库核心（重点）** | `wms_shipment`、`wms_shipment_detail` | 原 10 表 + **新增** | 发货包裹与包裹内商品明细（支持一单多包） |
| **库存与追溯（重点）** | `wms_inventory`、`wms_inventory_trans` | 原 10 表 | 实时库存（在库/已分配/可用）与出入库流水 |
| **基础资料** | `wms_products`、`wms_product_categories` | 原 10 表 + **新增** | 物资信息与物资类别（树形/一级分类） |
| **基础资料** | `wms_warehouses`、`wms_cargo_owners` | **新增** + 原 10 表 | 多仓库信息与货主信息 |
| **入库轻量模块** | `wms_stock_in_orders`、`wms_stock_in_order_items` | **新增** | 入库单主表与明细（精简流程，满足入库/打印/统计） |
| **系统安全** | `wms_sys_user` | **新增** | 系统登录用户表（管理员/库管员账号、加盐 SHA-256 哈希、状态与登录时间） |

### 已知数据与表结构说明

1. **金额统计字段（已补充）**：已通过 `docs/sql/wms_add_price_columns.sql` 在 `wms_products` 新增 `unit_price DECIMAL(10,2)`，并在 `wms_stock_in_order_items`、`wms_out_orders_items` 新增 `unit_price DECIMAL(10,2)` 与 `amount DECIMAL(12,2)`，同时回填了存量商品参考单价与明细金额。
2. **存量数据卫生**：`docs/星辰WMS仓储业务需求.md` 第 5 节记录了原 10 表中部分库存数量不一致、唯一键缺 `warehouse_id`、`OUTBOUND` 历史流水未关联单号等问题，开发和测试时以新流程数据为准，修改唯一索引前先确认。

## 3. 课设功能范围与优先级

遵循**出库做深、其余做轻**原则：

### P0：出库核心闭环（重点展示）
- **出库单管理**：新增/编辑/删除/查询出库单与明细、**打印出库单**（前端 `@media print` 规范单据排版）。
- **库存校验与防超卖**：物资可用数量小于出库数量时**禁止出库**；分配时占位（支持效期优先 FEFO）、事务 + 并发防超卖（行锁或条件更新 `available_quantity >= qty`）。
- **出库作业扩展**：库存分配、取消释放占用、波次组波与拣货/短拣处理、打包发货（含一单多包与交接实扣库存）、自动写入 `wms_inventory_trans` 流水。
- **出库查询与多维统计**：按出库单号/仓库/货主/物资种类/名称/时间查询；按**月、季度、年、物资种类、物资名称**统计出库数量与金额。

### P1：基础资料与库存查询
- **物资管理**：物资类别（`wms_product_categories`）与物资信息（`wms_products`）的录入、修改、删除、按分类查询。
- **仓库管理**：多仓库（`wms_warehouses`）的录入、修改、删除与状态维护。
- **货主管理**：沿用并补全 `wms_cargo_owners` 的增删改查。
- **库存查询与流水**：按仓库、物资种类、物资名称、库位、批次查询在库/已分配/可用数量，展示库存流水与效期/低库存预警（对应课设第 10 项扩展统计）。

### P2：精简入库模块（满足课设，不堆复杂度）
- **入库操作与打印**：录入入库单及明细 → 确认入库（直接增加 `wms_inventory` 在库与可用数量，并写入 `INBOUND` 流水）→ **打印入库单**。不做复杂的预约/质检/上架任务拆分。
- **入库查询与多维统计**：按入库单号/仓库/物资种类/名称/时间查询；按**月、季度、年、物资种类、物资名称**统计入库数量与金额。

### P3：安全性、完整性与备份恢复（课设第 11 项）
- **安全性**：轻量账号登录认证（如 Token + 角色区分管理员/库管员，密码加密存储）与操作人记录。
- **完整性**：关键业务使用数据库事务（`@Transactional`）、唯一约束与后端参数校验，防止脏数据与负库存。
- **备份与恢复**：提供数据库备份（导出 SQL 文件）与恢复（导入 SQL 恢复）功能及操作记录，并在界面提供入口。

## 4. 常用命令与验证门禁

- **后端编译与打包**（在 `nova_wms_backend/` 执行）：
  ```bash
  ./mvnw test-compile
  ./mvnw package
  ```
- **前端类型检查与构建**（在 `navo_wms_fortend/` 执行）：
  ```bash
  npm run dev
  npm run build   # 先跑 vue-tsc --noEmit 再执行 vite build
  ```
- **提交/交付前验证**：后端改动至少通过 `./mvnw test-compile`（有测试跑 `./mvnw test`）；前端改动至少通过 `npm run build`；接口联调时将 `.env.development` 中 `VITE_OUTBOUND_USE_MOCK` 置为 `false` 并通过 `src/api/` 统一请求，不把请求散落在组件内。

## 5. 开发约定

- 统一使用简体中文编写注释、文档与界面文案；后端统一返回 `com.ck.it.result.Result`。
- 涉及现有表结构修改（`ALTER TABLE`）、删除文件或 Git 提交前，先向用户确认。
- 严格遵循 KISS/YAGNI：出库模块保证业务严谨与流程闭环，入库、认证、备份模块采用直观简洁的实现方案。
