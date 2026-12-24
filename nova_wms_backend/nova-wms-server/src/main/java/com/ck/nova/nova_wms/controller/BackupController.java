package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.service.BackupService;
import com.ck.nova.nova_wms.vo.BackupFileVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * 数据库备份与恢复接口
 */
@Tag(name = "14. 备份与恢复", description = "导出 16 张核心基表 SQL 快照、下载与安全恢复（仅 ADMIN 角色可操作）")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/system/backups")
public class BackupController {

    private final BackupService backupService;

    @Operation(summary = "查询备份文件列表")
    @GetMapping
    public Result<List<BackupFileVo>> list() {
        return Result.ok(backupService.listBackups());
    }

    @Operation(summary = "立即创建数据库 SQL 备份（仅管理员）")
    @PostMapping
    public Result<BackupFileVo> create() {
        return Result.ok(backupService.createBackup());
    }

    @Operation(summary = "下载指定备份 SQL 文件")
    @GetMapping("/{fileName}/download")
    public ResponseEntity<Resource> download(@PathVariable String fileName) {
        Path file = backupService.resolveBackupFile(fileName);
        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @Operation(summary = "从指定 SQL 备份恢复数据库（仅管理员，保留触发器与视图）")
    @PostMapping("/{fileName}/restore")
    public Result<Map<String, Object>> restore(@PathVariable String fileName) {
        return Result.ok(backupService.restoreBackup(fileName));
    }
}
