package com.ck.nova.nova_wms.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 确认入库请求参数（可选）
 */
@Data
public class InboundConfirmDto {

    /** 储位编码（默认 A-01-01） */
    private String locationCode;

    /** 批次号（默认 IN-yyyyMMdd） */
    private String batchNumber;

    /** 保质期到期日（可选） */
    private LocalDate expiryDate;
}
