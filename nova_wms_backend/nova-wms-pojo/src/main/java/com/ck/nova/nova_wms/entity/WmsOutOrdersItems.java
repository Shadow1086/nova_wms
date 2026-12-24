package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("wms_out_orders_items")
public class WmsOutOrdersItems {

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

    /** 出库单id */
    private String orderId;

    /** 商品id */
    private String skuId;

    /** 预期出库数量 */
    private Integer expectedQuantity;

    /** 分配数量 */
    private Integer allocatedQuantity;

    /** 拣货数量 */
    private Integer pickedQuantity;

    /** 打包数量 */
    private Integer packedQuantity;

    /** 出库单价(元) */
    private BigDecimal unitPrice;

    /** 明细金额(元) */
    private BigDecimal amount;

    /** 批次号 */
    private String batchNumber;

    /** 保质期 */
    private LocalDate expiryDate;

    /** 状态 */
    private String status;

    /** 租户ID */
    private Integer tenantId;
}

