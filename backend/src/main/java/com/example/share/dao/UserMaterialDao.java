package com.example.share.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserMaterialDao {

    private final JdbcTemplate jdbcTemplate;

    public UserMaterialDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(long userId, long materialId) {
        jdbcTemplate.update("INSERT OR IGNORE INTO user_materials(user_id, material_id, saved_at) VALUES(?,?,?)",
                userId, materialId, String.valueOf(System.currentTimeMillis()));
    }

    public void unsave(long userId, long materialId) {
        jdbcTemplate.update("DELETE FROM user_materials WHERE user_id = ? AND material_id = ?", userId, materialId);
    }
}
