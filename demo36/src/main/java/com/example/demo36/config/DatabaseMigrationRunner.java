package com.example.demo36.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseMigrationRunner implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        createAttendanceTableIfMissing();
        addColumnIfMissing("worker", "toilet_name",
                "ALTER TABLE worker ADD COLUMN toilet_name VARCHAR(100) NULL COMMENT '保洁公厕' AFTER address");
        addColumnIfMissing("worker", "cleaning_time",
                "ALTER TABLE worker ADD COLUMN cleaning_time VARCHAR(50) NULL COMMENT '清洁时间' AFTER toilet_name");
        addColumnIfMissing("worker", "attendance_today",
                "ALTER TABLE worker ADD COLUMN attendance_today TINYINT DEFAULT 0 COMMENT '今日考勤: 1-已考勤, 0-未考勤' AFTER cleaning_time");
        try {
            jdbcTemplate.execute("ALTER TABLE worker MODIFY COLUMN status TINYINT DEFAULT 1 COMMENT '状态: 1-在职, 2-假期中, 0-离职'");
        } catch (Exception e) {
            log.warn("Worker status column migration skipped: {}", e.getMessage());
        }
    }

    private void createAttendanceTableIfMissing() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS attendance_record (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '考勤ID'," +
                "worker_id BIGINT NOT NULL COMMENT '工人ID'," +
                "work_date DATE NOT NULL COMMENT '考勤日期'," +
                "check_in_time DATETIME NULL COMMENT '签到时间'," +
                "check_out_time DATETIME NULL COMMENT '签退时间'," +
                "status VARCHAR(20) DEFAULT 'NORMAL' COMMENT '状态'," +
                "location VARCHAR(200) NULL COMMENT '位置'," +
                "note VARCHAR(500) NULL COMMENT '备注'," +
                "created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
                "UNIQUE KEY uk_worker_date (worker_id, work_date)," +
                "INDEX idx_work_date (work_date)," +
                "INDEX idx_status (status)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表'");
    }

    private void addColumnIfMissing(String tableName, String columnName, String ddl) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                Integer.class,
                tableName,
                columnName
        );
        if (count != null && count > 0) {
            return;
        }
        jdbcTemplate.execute(ddl);
        log.info("Database migration applied: {}.{}", tableName, columnName);
    }
}
