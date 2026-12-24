package com.ck.nova.nova_wms.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 货主信息视图对象
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CargoOwnerFetchVo {
    private String id;
    private String createBy;
    private LocalDateTime createTime;
    private String sysOrgCode;
    private String ownerCode;
    private String ownerName;
    private String country;
    private String city;
    private String address;
    private String email;
    private String phone;
    private String legalPerson;
    /** 资质有效期 */
    private LocalDate licenseValidDate;
    /** 联系人 */
    private String contactPerson;
    /** 联系人电话 */
    private String contactPhone;
    private String remarks;
    /** 状态 */
    private String status;
}
