package com.ck.nova.nova_wms.dto;

/**
 * 货主分页查询参数（兼容 pageNum 与 pageNo）
 */
public record CargoOwnerFetchDto(
        Integer pageNum,
        Integer pageNo,
        Integer pageSize,
        String ownerName,
        String keyword,
        String status,
        String sysOrgCode
) {
    public int resolvedPageNo() {
        if (pageNo != null && pageNo > 0) {
            return pageNo;
        }
        if (pageNum != null && pageNum > 0) {
            return pageNum;
        }
        return 1;
    }

    public int resolvedPageSize() {
        return (pageSize != null && pageSize > 0) ? pageSize : 10;
    }
}
