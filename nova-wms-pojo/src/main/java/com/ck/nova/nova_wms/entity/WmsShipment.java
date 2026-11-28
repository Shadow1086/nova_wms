package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wms_shipment")
public class WmsShipment {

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

    /** 包裹编码 */
    private String shipmentNo;

    /** 出库单id */
    private String orderId;

    /** 波次id */
    private String waveId;

    /** 包裹类型 */
    private String shipmentType;

    /** 承运商id */
    private String carrierId;

    /** 物流单号 */
    private String trackingNo;

    /** 包材id */
    private String packagingId;

    /** 总重量 */
    private Double totalWeight;

    /** 重量单位 */
    private String weightUnit;

    /** 长 */
    private Double sizeLength;

    /** 宽 */
    private Double sizeWidth;

    /** 高 */
    private Double sizeHeight;

    /** 尺寸单位 */
    private String sizeUnit;

    /** 总体积 */
    private Double totalVolume;

    /** 体积单位 */
    private String volumeUnit;

    /** 包裹件数 */
    private Integer packageCount;

    /** 送货地址 */
    private String fromAddress;

    /** 收货地址 */
    private String toAddress;

    /** 联系方式 */
    private String contact;

    /** 预计到达时间 */
    private LocalDateTime estimatedArrival;

    /** 实际发货时间 */
    private LocalDateTime actualDeparture;

    /** 实际到达时间 */
    private LocalDateTime actualArrival;

    /** 状态 */
    private String status;

    /** 打包人 */
    private String packerId;

    /** 发货人 */
    private String shipperId;

    /** 运单pdf */
    private String waybillPdf;

    /** 租户ID */
    private Integer tenantId;
}

