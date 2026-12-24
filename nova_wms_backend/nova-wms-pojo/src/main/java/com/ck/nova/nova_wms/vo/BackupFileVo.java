package com.ck.nova.nova_wms.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 数据库备份文件元数据视图对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BackupFileVo {

    private String fileName;
    private long sizeBytes;
    private LocalDateTime createTime;
}
