package com.employment.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class DatabaseCheck implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("========================================");
        System.out.println("数据库连接检查");
        System.out.println("========================================");

        try {
            // 测试数据库连接
            String version = jdbcTemplate.queryForObject("SELECT VERSION()", String.class);
            System.out.println("✓ MySQL版本: " + version);

            // 检查数据库是否存在
            String dbName = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
            System.out.println("✓ 当前数据库: " + dbName);

            if (!"employment_system".equals(dbName)) {
                System.err.println("✗ 错误：当前数据库不是 employment_system");
                System.err.println("  请确保在 application.yml 中配置了正确的数据库名称");
                System.err.println("  或已执行 schema.sql 创建数据库");
            }

            // 检查表是否存在
            List<String> tables = jdbcTemplate.queryForList(
                "SHOW TABLES",
                String.class
            );

            System.out.println("\n表列表:");
            if (tables.isEmpty()) {
                System.err.println("✗ 数据库中没有表！");
                System.err.println("  请执行 schema.sql 初始化数据库");
            } else {
                for (String table : tables) {
                    System.out.println("  ✓ " + table);

                    // 检查表的行数
                    Long count = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM " + table,
                        Long.class
                    );
                    System.out.println("    数据量: " + count + " 条");
                }
            }

            // 检查students表结构
            if (tables.contains("students")) {
                System.out.println("\nstudents 表结构:");
                List<Map<String, Object>> columns = jdbcTemplate.queryForList(
                    "DESCRIBE students"
                );
                for (Map<String, Object> column : columns) {
                    System.out.println("  " + column.get("Field") + ": " + column.get("Type"));
                }
            }

        } catch (Exception e) {
            System.err.println("✗ 数据库连接失败！");
            System.err.println("  错误信息: " + e.getMessage());
            System.err.println("\n请检查：");
            System.err.println("  1. MySQL服务是否已启动");
            System.err.println("  2. 数据库连接配置是否正确（application.yml）");
            System.err.println("  3. 是否已创建 employment_system 数据库");
            System.err.println("  4. 是否已执行 schema.sql 初始化表结构");
        }

        System.out.println("========================================\n");
    }
}
