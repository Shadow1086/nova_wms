package com.ck.nova.nova_wms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("wms_cargo_owners")
public class WmsCargoOwners {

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

    /** 货主编码 */
    private String ownerCode;

    /** 货主名称 */
    private String ownerName;

    /** 国家 */
    private String country;

    /** 城市 */
    private String city;

    /** 地址 */
    private String address;

    /** 邮编 */
    private String postalCode;

    /** 邮箱 */
    private String email;

    /** 电话 */
    private String phone;

    /** 法人代表 */
    private String legalPerson;

    /** 联系人 */
    private String contactPerson;

    /** 联系人电话 */
    private String contactPhone;

    /** 许可证号码 */
    private String licenseNumber;

    /** 许可证有效期 */
    private LocalDate licenseValidDate;

    /** 许可证附件 */
    private String licenseAttachment;

    /** 统一社会信用代码 */
    private String usci;

    /** 营业执照附件路径 */
    private String businessLicenseAttachment;

    /** 结算币种 */
    private String settlementCurrency;

    /** 备注 */
    private String remarks;

    /** 状态 */
    private String status;

    /** 租户ID */
    private Integer tenantId;
}

