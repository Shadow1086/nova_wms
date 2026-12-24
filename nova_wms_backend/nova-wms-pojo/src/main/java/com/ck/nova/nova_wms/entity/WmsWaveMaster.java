package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wms_wave_master")
public class WmsWaveMaster {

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

    /** 波次编号 */
    private String waveNo;

    /** 仓库id */
    private String warehouseId;

    /** 储区id */
    private String zoneId;

    /** 波次策略 */
    private String waveRuleId;

    /** 订单数量 */
    private Integer totalOrders;

    /** sku种类数量 */
    private Integer totalItems;

    /** 状态 */
    private String status;

    /** 备注 */
    private String remark;

    /** sku数量 */
    private Integer totalSkus;

    /** 拣货数量 */
    private Integer pickedQuantity;

    /** 分拣数量 */
    private Integer sortingQuantity;

    /** 分拣订单数 */
    private Integer sortingOrderQuantity;

    /** 租户ID */
    private Integer tenantId;

    /** 拣货路径 */
    private String pickPath;

    /** 拣货路径图片 */
    private String pickPathImg;
}

