package com.example.share.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SchemaTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void tablesExist() {
        List<String> tables = jdbcTemplate.queryForList(
                "SELECT name FROM sqlite_master WHERE type='table'", String.class);
        for (String t : new String[]{"users", "sessions", "materials",
                "user_materials", "posts", "replies", "post_materials"}) {
            assertTrue(tables.contains(t), "缺少表: " + t);
        }
    }
}
