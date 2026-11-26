package com.employment.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

@Component
@Order(1)
public class DatabaseCheck implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        System.out.println("========================================");
        System.out.println("数据库连接检查");
        System.out.println("========================================");

        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            String product = meta.getDatabaseProductName();
            String version = meta.getDatabaseProductVersion();
            System.out.println("✓ 数据库类型: " + product + " (" + version + ")");

            String catalog = conn.getCatalog();
            if (catalog != null) {
                System.out.println("✓ 当前数据库: " + catalog);
            }

            List<String> tables = new ArrayList<>();
            try (ResultSet rs = meta.getTables(catalog, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    tables.add(rs.getString("TABLE_NAME"));
                }
            }
            System.out.println("✓ 检测到数据表数量: " + tables.size());
            if (!tables.isEmpty()) {
                Long studentCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM students", Long.class);
                System.out.println("✓ 学生记录数: " + studentCount);
            }
        } catch (Exception e) {
            System.err.println("⚠ 数据库检查提示: " + e.getMessage());
        }

        System.out.println("========================================\n");
    }
}
