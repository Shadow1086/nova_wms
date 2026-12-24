package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("wms_inventory")
public class WmsInventory {

    @TableId(type = IdType.ASSIGN_UUID)
    /** 主键 */
    private String id;

    /** 创建人 */
    private String createBy;

    /** 创建日期 */
    private LocalDateTime createTime;

    /** 更新人 */
    private String updateBy;

    /** 更新日期 */
    private LocalDateTime updateTime;

    /** 所属部门 */
    private String sysOrgCode;

    /** 商品id */
    private String productId;

    /** 储位编码 */
    private String locationCode;

    /** 容器编码 */
    private String containerCode;

    /** 在库数量 */
    private Integer stockQuantity;

    /** 分配数量 */
    private Integer allocatedQuantity;

    /** 可用数量 */
    private Integer availableQuantity;

    /** 批次号 */
    private String batchNumber;

    /** 入库时间 */
    private LocalDateTime stockInTime;

    /** 保质期 */
    private LocalDate expiryDate;

    /** 货主id */
    private String ownerId;

    /** 是否可售 */
    private String isSellable;

    /** 仓库id */
    private String warehouseId;

    /** 租户ID */
    private Integer tenantId;
}

