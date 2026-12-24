package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("wms_products")
public class WmsProducts {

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

    /** 商品名称 */
    private String productName;

    /** 货主id */
    private String ownerId;

    /** 商品编码 */
    private String productCode;

    /** 商品条码 */
    private String productBarcode;

    /** 宽 */
    private Double width;

    /** 长 */
    private Double length;

    /** 高 */
    private Double height;

    /** 体积 */
    private Double volume;

    /** 毛重 */
    private Double grossWeight;

    /** 净重 */
    private Double netWeight;

    /** 商品一级分类id */
    private String categoryId;

    /** 包装规格 */
    private String packagingSpec;

    /** 养护周期(天) */
    private Integer maintenanceCycle;

    /** 保质期(天) */
    private Integer shelfLife;

    /** 计量单位 */
    private String unit;

    /** 参考单价(元) */
    private BigDecimal unitPrice;

    /** 是否保质期管控 */
    private Integer isExpiryControlled;

    /** 状态 */
    private String status;

    /** 供应商条码 */
    private String supplierBarcode;

    /** 商品批次 */
    private String productBatch;

    /** 商品规格 */
    private String productSpec;

    /** 商品品牌 */
    private String productBrand;

    /** 租户ID */
    private Integer tenantId;
}

