package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wms_inventory_trans")
public class WmsInventoryTrans {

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

    /** 变更数量 */
    private Integer changeQuantity;

    /** 变更类型 */
    private String transactionType;

    /** 关联单据号 */
    private String referenceNumber;

    /** 备注 */
    private String remarks;

    /** 变更时间 */
    private LocalDateTime transactionTime;

    /** 批次号 */
    private String batchNumber;

    /** 租户ID */
    private Integer tenantId;
}

