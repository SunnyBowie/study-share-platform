package com.example.share.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class SessionDao {

    private final JdbcTemplate jdbcTemplate;

    public SessionDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String create(long userId) {
        String token = UUID.randomUUID().toString();
        jdbcTemplate.update("INSERT INTO sessions(token, user_id, created_at) VALUES(?,?,?)",
                token, userId, String.valueOf(System.currentTimeMillis()));
        return token;
    }

    public Long findUserByToken(String token) {
        List<Long> list = jdbcTemplate.query(
                "SELECT user_id FROM sessions WHERE token = ?",
                (rs, i) -> rs.getLong("user_id"), token);
        return list.isEmpty() ? null : list.get(0);
    }

    public void delete(String token) {
        jdbcTemplate.update("DELETE FROM sessions WHERE token = ?", token);
    }
}
