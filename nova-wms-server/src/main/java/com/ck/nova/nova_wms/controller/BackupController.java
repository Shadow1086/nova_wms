package com.ck.nova.nova_wms.controller;

import com.ck.it.result.Result;
import com.ck.nova.nova_wms.service.BackupService;
import com.ck.nova.nova_wms.vo.BackupFileVo;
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
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/system/backups")
public class BackupController {

    private final BackupService backupService;

    @GetMapping
    public Result<List<BackupFileVo>> list() {
        return Result.ok(backupService.listBackups());
    }

    @PostMapping
    public Result<BackupFileVo> create() {
        return Result.ok(backupService.createBackup());
    }

    @GetMapping("/{fileName}/download")
    public ResponseEntity<Resource> download(@PathVariable String fileName) {
        Path file = backupService.resolveBackupFile(fileName);
        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @PostMapping("/{fileName}/restore")
    public Result<Map<String, Object>> restore(@PathVariable String fileName) {
        return Result.ok(backupService.restoreBackup(fileName));
    }
}
