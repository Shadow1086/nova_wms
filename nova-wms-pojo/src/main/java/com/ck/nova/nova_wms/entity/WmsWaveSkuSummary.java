package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wms_wave_sku_summary")
public class WmsWaveSkuSummary {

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

    /** 波次id */
    private String waveId;

    /** 商品id */
    private String skuId;

    /** 货主id */
    private String ownerId;

    /** 商品条码 */
    private String productBarcode;

    /** 储位编码 */
    private String locationCode;

    /** 批次号 */
    private String batchNumber;

    /** 容器编码 */
    private String containerCode;

    /** 分配数量 */
    private Integer allocatedQuantity;

    /** 拣货数量 */
    private Integer pickedQuantity;

    /** 状态 */
    private String status;

    /** 租户ID */
    private Integer tenantId;
}

