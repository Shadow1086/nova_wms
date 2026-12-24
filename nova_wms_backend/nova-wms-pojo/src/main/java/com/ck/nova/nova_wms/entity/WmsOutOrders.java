package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wms_out_orders")
public class WmsOutOrders {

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

    /** 出库单号 */
    private String orderNo;

    /** 出库类型 */
    private String orderType;

    /** 订单来源 */
    private String orderSource;

    /** 来源单号 */
    private String orderSourceNo;

    /** 仓库id */
    private String warehouseId;

    /** 货主id */
    private String ownerId;

    /** 客户id */
    private String customerId;

    /** 预计发货时间 */
    private LocalDateTime expectedShipTime;

    /** 实际发货时间 */
    private LocalDateTime actualShipTime;

    /** 总商品数量 */
    private Integer totalQuantity;

    /** 总sku种类数 */
    private Integer totalSku;

    /** 总重量 */
    private Integer totalWeight;

    /** 总体积 */
    private Integer totalVolume;

    /** 承运商编码 */
    private String carrierCode;

    /** 收货人 */
    private String consignee;

    /** 收货时间 */
    private LocalDateTime shippingTime;

    /** 收货地址 */
    private String shippingAddress;

    /** 联系方式 */
    private String contact;

    /** 状态 */
    private String status;

    /** 备注 */
    private String remark;

    /** 波次id */
    private String waveId;

    /** 是否创建运单 */
    private String createdWaybill;

    /** 包裹策略 */
    private String shipmentStrategy;

    /** 收件人省 */
    private String shippingProvince;

    /** 收件人市 */
    private String shippingCity;

    /** 收件人县区 */
    private String shippingCounty;

    /** 省市区编码 */
    private String region;

    /** 租户ID */
    private Integer tenantId;
}

