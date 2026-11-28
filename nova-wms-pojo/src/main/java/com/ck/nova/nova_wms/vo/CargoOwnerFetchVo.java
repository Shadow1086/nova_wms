package com.ck.nova.nova_wms.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Package: com.ck.nova.nova_wms.vo
 * Description:
 *
 * {@code @Author} Liang-ht
 * {@code @Create} 2026-2026/11/27 20:49
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CargoOwnerFetchVo {
	private String id;
	private String createBy;
	private LocalDateTime createTime;
	private String sysOrgCode;
	private String ownerName;
	/* 资质有效期 */
	private LocalDateTime licenseValidDate;
	/* 联系人 */
	private String contactPerson;
	/* 联系人电话 */
	private String contactPhone;
	/* 状态 */
	private String status;

}
