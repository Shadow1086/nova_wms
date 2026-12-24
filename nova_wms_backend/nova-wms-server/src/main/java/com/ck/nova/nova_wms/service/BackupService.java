package com.ck.nova.nova_wms.service;

import com.ck.it.constant.ResultCode;
import com.ck.it.exception.BusinessException;
import com.ck.nova.nova_wms.config.AuthContext;
import com.ck.nova.nova_wms.vo.BackupFileVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * 数据库备份与恢复服务（纯 JDBC 实现，导出/恢复全部 wms_* 表）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BackupService {

    private static final Pattern SAFE_FILENAME = Pattern.compile("^[a-zA-Z0-9._-]+\\.sql$");
    private static final DateTimeFormatter FILE_TIME_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter SQL_DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DataSource dataSource;

    /**
     * 获取备份目录路径（不存在时自动创建）
     */
    private Path getBackupDir() {
        Path dir = Paths.get("backups").toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
        } catch (IOException ex) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "无法创建备份目录: " + ex.getMessage());
        }
        return dir;
    }

    /**
     * 列出所有 SQL 备份文件（按创建时间倒序）
     */
    public List<BackupFileVo> listBackups() {
        Path dir = getBackupDir();
        try (Stream<Path> stream = Files.list(dir)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".sql"))
                    .map(this::toBackupVo)
                    .sorted(Comparator.comparing(BackupFileVo::getCreateTime).reversed()
                            .thenComparing(BackupFileVo::getFileName, Comparator.reverseOrder()))
                    .toList();
        } catch (IOException ex) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "读取备份列表失败: " + ex.getMessage());
        }
    }

    /**
     * 执行全库 wms_* 表 SQL 备份（仅管理员可操作）
     */
    public BackupFileVo createBackup() {
        requireAdmin();
        Path dir = getBackupDir();
        String fileName = "wms_backup_" + LocalDateTime.now().format(FILE_TIME_FMT) + ".sql";
        Path targetFile = dir.resolve(fileName).normalize();

        try (Connection conn = dataSource.getConnection();
             BufferedWriter writer = Files.newBufferedWriter(targetFile, StandardCharsets.UTF_8)) {
            List<String> tables = queryWmsTables(conn);
            writer.write("-- 星辰 WMS 数据库逻辑备份\n");
            writer.write("-- 备份时间: " + LocalDateTime.now().format(SQL_DATETIME_FMT) + "\n");
            writer.write("-- 操作人: " + AuthContext.getUsernameOrDefault() + "\n");
            writer.write("-- 表数量: " + tables.size() + "\n\n");
            writer.write("SET NAMES utf8mb4;\n");
            writer.write("SET FOREIGN_KEY_CHECKS = 0;\n\n");

            for (String table : tables) {
                exportTable(conn, table, writer);
            }

            writer.write("SET FOREIGN_KEY_CHECKS = 1;\n");
            writer.flush();
            log.info("数据库备份完成: {}, 共导出 {} 张表", fileName, tables.size());
            return toBackupVo(targetFile);
        } catch (Exception ex) {
            try {
                Files.deleteIfExists(targetFile);
            } catch (IOException ignored) {
                // 清理失败不覆盖原始异常
            }
            log.error("数据库备份失败", ex);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "数据库备份失败: " + ex.getMessage());
        }
    }

    /**
     * 解析并校验待下载的备份文件路径
     */
    public Path resolveBackupFile(String fileName) {
        if (fileName == null || !SAFE_FILENAME.matcher(fileName).matches()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "非法的备份文件名");
        }
        Path dir = getBackupDir();
        Path file = dir.resolve(fileName).normalize();
        if (!file.startsWith(dir) || !Files.exists(file) || !Files.isRegularFile(file)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "备份文件不存在: " + fileName);
        }
        return file;
    }

    /**
     * 从指定 SQL 备份文件恢复数据库（仅管理员可操作）
     */
    public Map<String, Object> restoreBackup(String fileName) {
        requireAdmin();
        Path file = resolveBackupFile(fileName);
        String sqlContent;
        try {
            sqlContent = Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "读取备份文件失败: " + ex.getMessage());
        }

        List<String> statements = splitSqlStatements(sqlContent);
        int executedStatements = 0;
        int truncateTables = 0;
        int createTables = 0;

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
            try {
                for (String sql : statements) {
                    String trimmed = sql.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    stmt.execute(trimmed);
                    executedStatements++;
                    String upper = trimmed.toUpperCase();
                    if (upper.startsWith("TRUNCATE TABLE")) {
                        truncateTables++;
                    } else if (upper.startsWith("CREATE TABLE")) {
                        createTables++;
                    }
                }
            } finally {
                stmt.execute("SET FOREIGN_KEY_CHECKS = 1");
            }
            int restoredTables = truncateTables > 0 ? truncateTables : createTables;
            log.info("数据库恢复完成: {}, 执行语句 {} 条, 恢复表 {} 张", fileName, executedStatements, restoredTables);
            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("fileName", fileName);
            summary.put("executedStatements", executedStatements);
            summary.put("restoredTables", restoredTables);
            summary.put("restoredAt", LocalDateTime.now().format(SQL_DATETIME_FMT));
            return summary;
        } catch (SQLException ex) {
            log.error("数据库恢复失败: {}", fileName, ex);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "数据库恢复失败: " + ex.getMessage());
        }
    }

    private void requireAdmin() {
        if (!"ADMIN".equals(AuthContext.getRole())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅系统管理员可执行备份或恢复操作");
        }
    }

    private List<String> queryWmsTables(Connection conn) throws SQLException {
        List<String> tables = new ArrayList<>();
        // 仅导出基表（排除视图），恢复时不破坏视图与函数
        String sql = "SELECT table_name FROM information_schema.tables "
                + "WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE' "
                + "AND table_name LIKE 'wms_%' ORDER BY table_name";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tables.add(rs.getString(1));
            }
        }
        return tables;
    }

    private void exportTable(Connection conn, String table, BufferedWriter writer)
            throws SQLException, IOException {
        writer.write("-- ----------------------------\n");
        writer.write("-- 表结构与数据: " + table + "\n");
        writer.write("-- ----------------------------\n");

        // 使用 CREATE TABLE IF NOT EXISTS + TRUNCATE 代替 DROP TABLE，避免恢复时级联删除表上的触发器
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SHOW CREATE TABLE `" + table + "`")) {
            if (rs.next()) {
                String createSql = rs.getString(2).replaceFirst("(?i)^CREATE TABLE\\s+", "CREATE TABLE IF NOT EXISTS ");
                writer.write(createSql);
                writer.write(";\n");
            }
        }
        writer.write("TRUNCATE TABLE `" + table + "`;\n\n");

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM `" + table + "`")) {
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();
            StringBuilder colPrefix = new StringBuilder("INSERT INTO `").append(table).append("` (");
            for (int i = 1; i <= colCount; i++) {
                if (i > 1) {
                    colPrefix.append(", ");
                }
                colPrefix.append('`').append(meta.getColumnName(i)).append('`');
            }
            colPrefix.append(") VALUES (");
            String insertPrefix = colPrefix.toString();

            while (rs.next()) {
                writer.write(insertPrefix);
                for (int i = 1; i <= colCount; i++) {
                    if (i > 1) {
                        writer.write(", ");
                    }
                    writer.write(formatSqlValue(rs.getObject(i)));
                }
                writer.write(");\n");
            }
            writer.write("\n");
        }
    }

    private String formatSqlValue(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof Boolean bool) {
            return bool ? "1" : "0";
        }
        if (value instanceof Number) {
            return value.toString();
        }
        if (value instanceof byte[] bytes) {
            StringBuilder hex = new StringBuilder("0x");
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        }
        String text;
        if (value instanceof Timestamp ts) {
            text = ts.toLocalDateTime().format(SQL_DATETIME_FMT);
        } else if (value instanceof LocalDateTime ldt) {
            text = ldt.format(SQL_DATETIME_FMT);
        } else {
            text = value.toString();
        }
        StringBuilder escaped = new StringBuilder("'");
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '\\' -> escaped.append("\\\\");
                case '\'' -> escaped.append("''");
                case '\r' -> escaped.append("\\r");
                case '\n' -> escaped.append("\\n");
                case '\0' -> escaped.append("\\0");
                default -> escaped.append(c);
            }
        }
        escaped.append('\'');
        return escaped.toString();
    }

    /**
     * 按分号安全拆分 SQL 脚本（支持单引号字符串、反斜杠转义及单行注释）
     */
    private List<String> splitSqlStatements(String script) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;
        boolean inLineComment = false;
        int len = script.length();

        for (int i = 0; i < len; i++) {
            char c = script.charAt(i);
            char next = (i + 1 < len) ? script.charAt(i + 1) : '\0';

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                }
                continue;
            }
            if (!inSingleQuote && c == '-' && next == '-') {
                inLineComment = true;
                i++;
                continue;
            }
            if (inSingleQuote) {
                current.append(c);
                if (c == '\\' && i + 1 < len) {
                    current.append(next);
                    i++;
                } else if (c == '\'') {
                    if (next == '\'') {
                        current.append(next);
                        i++;
                    } else {
                        inSingleQuote = false;
                    }
                }
                continue;
            }
            if (c == '\'') {
                inSingleQuote = true;
                current.append(c);
            } else if (c == ';') {
                String stmt = current.toString().trim();
                if (!stmt.isEmpty()) {
                    result.add(stmt);
                }
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        String tail = current.toString().trim();
        if (!tail.isEmpty()) {
            result.add(tail);
        }
        return result;
    }

    private BackupFileVo toBackupVo(Path file) {
        try {
            BasicFileAttributes attrs = Files.readAttributes(file, BasicFileAttributes.class);
            Instant instant = attrs.lastModifiedTime().toInstant();
            return BackupFileVo.builder()
                    .fileName(file.getFileName().toString())
                    .sizeBytes(attrs.size())
                    .createTime(LocalDateTime.ofInstant(instant, ZoneId.systemDefault()))
                    .build();
        } catch (IOException ex) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "读取备份文件属性失败: " + ex.getMessage());
        }
    }
}
